package com.javahire.service;

import com.javahire.domain.*;
import com.javahire.dto.PortalDtos.SyncResult;
import com.javahire.repository.JobRepository;
import com.javahire.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Aggregates live jobs across ALL categories (engineering, design, marketing, sales, finance,
 * product, support, HR, operations, QA, writing, etc.) from free public no-key job APIs:
 * Remotive, Jobicy, and Arbeitnow.
 */
@Service
public class ExternalJobSyncService {

    private static final Logger log = LoggerFactory.getLogger(ExternalJobSyncService.class);

    private static final String REMOTIVE_URL = "https://remotive.com/api/remote-jobs?limit=60";
    private static final String JOBICY_URL = "https://jobicy.com/api/v2/remote-jobs?count=50";
    private static final String ARBEITNOW_URL = "https://www.arbeitnow.com/api/job-board-api";

    private static final Pattern BLOCK_TAGS = Pattern.compile("(?i)</?(p|div|li|br|h[1-6]|tr)[^>]*>");
    private static final Pattern ANY_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern MULTI_SPACE = Pattern.compile("[ \\t]{2,}");
    private static final Pattern MULTI_NEWLINE = Pattern.compile("\\n{3,}");
    private static final Pattern NUMERIC_ENTITY = Pattern.compile("&#(\\d+);");

    private final boolean enabled;
    private final boolean syncOnStartup;
    private final int perSourceLimit;
    private final RestClient restClient;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate txTemplate;
    private final AtomicBoolean syncing = new AtomicBoolean(false);

    public ExternalJobSyncService(@Value("${app.external-sync.enabled:true}") boolean enabled,
                                  @Value("${app.external-sync.on-startup:true}") boolean syncOnStartup,
                                  @Value("${app.external-sync.per-source-limit:35}") int perSourceLimit,
                                  JobRepository jobRepository,
                                  UserRepository userRepository,
                                  UserService userService,
                                  PasswordEncoder passwordEncoder,
                                  TransactionTemplate txTemplate) {
        this.enabled = enabled;
        this.syncOnStartup = syncOnStartup;
        this.perSourceLimit = Math.max(1, Math.min(perSourceLimit, 100));
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.txTemplate = txTemplate;

        SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
        rf.setConnectTimeout((int) Duration.ofSeconds(8).toMillis());
        rf.setReadTimeout((int) Duration.ofSeconds(15).toMillis());
        this.restClient = RestClient.builder()
                .requestFactory(rf)
                .defaultHeader("User-Agent", "JavaHire/1.0 (+https://javahire-job-portal.onrender.com)")
                .build();
    }

    public record ExternalJobRecord(
            String source,
            String externalId,
            String title,
            String companyName,
            String category,
            String location,
            WorkMode workMode,
            EmploymentType employmentType,
            ExperienceLevel experienceLevel,
            Integer salaryMin,
            Integer salaryMax,
            String currency,
            String skills,
            String summary,
            String description,
            String applyUrl
    ) {}

    @EventListener(ApplicationReadyEvent.class)
    public void triggerStartupSync() {
        if (!enabled || !syncOnStartup) return;
        Thread.ofVirtual().name("external-job-sync-startup").start(() -> {
            try {
                SyncResult res = syncAll();
                log.info("Startup external job sync completed: {}", res.summary());
            } catch (Exception ex) {
                log.warn("Startup external job sync skipped due to error: {}", ex.getMessage());
            }
        });
    }

    @Scheduled(cron = "${app.external-sync.cron:0 0 */6 * * *}")
    public void scheduledSync() {
        if (!enabled) return;
        SyncResult res = syncAll();
        log.info("Scheduled external job sync: {}", res.summary());
    }

    public SyncResult syncAll() {
        if (!syncing.compareAndSet(false, true)) {
            return new SyncResult(0, 0, 0, "A live job sync is already running.");
        }
        int added = 0;
        int skipped = 0;
        int failed = 0;
        List<String> notes = new ArrayList<>();
        try {
            User feedOwner = ensureFeedOwner();
            Company feedCompany = userService.getOrCreateCompany(feedOwner);

            List<ExternalJobRecord> remotive = safeFetch("Remotive", this::fetchRemotive, notes);
            if (remotive == null) failed++; else { int[] c = saveBatch(remotive, feedOwner, feedCompany); added += c[0]; skipped += c[1]; }

            List<ExternalJobRecord> jobicy = safeFetch("Jobicy", this::fetchJobicy, notes);
            if (jobicy == null) failed++; else { int[] c = saveBatch(jobicy, feedOwner, feedCompany); added += c[0]; skipped += c[1]; }

            List<ExternalJobRecord> arbeitnow = safeFetch("Arbeitnow", this::fetchArbeitnow, notes);
            if (arbeitnow == null) failed++; else { int[] c = saveBatch(arbeitnow, feedOwner, feedCompany); added += c[0]; skipped += c[1]; }

            String summary = "Added " + added + " live jobs (" + skipped + " already synced"
                    + (failed > 0 ? ", " + failed + " source(s) unavailable" : "") + ").";
            return new SyncResult(added, skipped, failed, summary);
        } finally {
            syncing.set(false);
        }
    }

    private List<ExternalJobRecord> safeFetch(String name, java.util.function.Supplier<List<ExternalJobRecord>> fn, List<String> notes) {
        try {
            List<ExternalJobRecord> items = fn.get();
            log.info("Fetched {} jobs from {}", items.size(), name);
            return items;
        } catch (Exception ex) {
            log.warn("Failed fetching from {}: {}", name, ex.getMessage());
            notes.add(name + " failed");
            return null;
        }
    }

    private int[] saveBatch(List<ExternalJobRecord> records, User owner, Company company) {
        int[] counts = new int[]{0, 0};
        Integer resAdded = txTemplate.execute(status -> {
            int a = 0;
            int s = 0;
            for (ExternalJobRecord r : records) {
                if (r.applyUrl() == null || !isSafeHttpUrl(r.applyUrl())) continue;
                if (jobRepository.existsByExternalSourceAndExternalId(r.source(), r.externalId())) {
                    s++;
                    continue;
                }
                Job job = new Job(company, owner,
                        truncate(r.title(), 160),
                        truncate(r.category(), 80),
                        truncate(r.location(), 120),
                        r.workMode(),
                        r.employmentType(),
                        r.experienceLevel(),
                        truncate(r.skills(), 500),
                        truncate(r.summary(), 320),
                        truncate(r.description(), 10000));
                job.setSalaryMin(r.salaryMin());
                job.setSalaryMax(r.salaryMax());
                job.setCurrency(r.currency() == null ? "USD" : truncate(r.currency(), 8));
                job.setStatus(JobStatus.OPEN);
                job.setFeatured(false);
                job.setExpiresAt(LocalDate.now().plusDays(30));
                job.setExternalSource(r.source());
                job.setExternalId(truncate(r.externalId(), 160));
                job.setExternalCompany(truncate(r.companyName(), 160));
                job.setApplyUrl(truncate(r.applyUrl(), 500));
                jobRepository.save(job);
                a++;
            }
            counts[1] += s;
            return a;
        });
        counts[0] = resAdded != null ? resAdded : 0;
        return counts;
    }

    private User ensureFeedOwner() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .findFirst()
                .orElseGet(() -> {
                    User bot = new User("feeds@javahire.dev", passwordEncoder.encode(UUID.randomUUID().toString()),
                            "JavaHire Live Feeds", Role.ADMIN);
                    bot.setEnabled(false);
                    return userRepository.save(bot);
                });
    }

    @SuppressWarnings("unchecked")
    List<ExternalJobRecord> fetchRemotive() {
        Map<String, Object> body = restClient.get().uri(REMOTIVE_URL).retrieve().body(Map.class);
        if (body == null || !(body.get("jobs") instanceof List<?> rawList)) return List.of();
        List<ExternalJobRecord> out = new ArrayList<>();
        for (Object item : rawList) {
            if (out.size() >= perSourceLimit) break;
            if (!(item instanceof Map<?, ?> m)) continue;
            String id = str(m.get("id"));
            String title = str(m.get("title"));
            String url = str(m.get("url"));
            if (id.isEmpty() || title.isEmpty() || url.isEmpty()) continue;

            String rawCategory = str(m.get("category"));
            String company = fallback(str(m.get("company_name")), "Hiring Company");
            String loc = fallback(str(m.get("candidate_required_location")), "Remote (Global)");
            String desc = cleanHtml(str(m.get("description")));
            String tags = joinList(m.get("tags"), 8);
            if (tags.isEmpty()) tags = rawCategory.isEmpty() ? "Remote" : rawCategory;

            out.add(new ExternalJobRecord(
                    "REMOTIVE", id, title, company,
                    normalizeCategory(rawCategory, title),
                    truncate(loc, 120),
                    WorkMode.REMOTE,
                    parseEmploymentType(str(m.get("job_type"))),
                    inferExperience(title, ""),
                    null, null, "USD",
                    tags,
                    makeSummary(desc, title + " at " + company),
                    desc.isEmpty() ? title + " at " + company + ". Apply on the company website for full details." : desc,
                    url
            ));
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    List<ExternalJobRecord> fetchJobicy() {
        Map<String, Object> body = restClient.get().uri(JOBICY_URL).retrieve().body(Map.class);
        if (body == null || !(body.get("jobs") instanceof List<?> rawList)) return List.of();
        List<ExternalJobRecord> out = new ArrayList<>();
        for (Object item : rawList) {
            if (out.size() >= perSourceLimit) break;
            if (!(item instanceof Map<?, ?> m)) continue;
            String id = str(m.get("id"));
            String title = str(m.get("jobTitle"));
            String url = str(m.get("url"));
            if (id.isEmpty() || title.isEmpty() || url.isEmpty()) continue;

            String industry = joinList(m.get("jobIndustry"), 2);
            String company = fallback(str(m.get("companyName")), "Hiring Company");
            String loc = fallback(str(m.get("jobGeo")), "Remote (Global)");
            String desc = cleanHtml(str(m.get("jobDescription")));
            String excerpt = cleanHtml(str(m.get("jobExcerpt")));
            String typeStr = joinList(m.get("jobType"), 1);
            Integer minSal = intOrNull(m.get("salaryMin"));
            Integer maxSal = intOrNull(m.get("salaryMax"));
            if (minSal != null && maxSal != null && minSal > maxSal) { int tmp = minSal; minSal = maxSal; maxSal = tmp; }
            String currency = fallback(str(m.get("salaryCurrency")), "USD").toUpperCase(Locale.ROOT);
            String skills = industry.isEmpty() ? "Remote" : industry;

            out.add(new ExternalJobRecord(
                    "JOBICY", id, title, company,
                    normalizeCategory(industry, title),
                    truncate(loc, 120),
                    WorkMode.REMOTE,
                    parseEmploymentType(typeStr),
                    inferExperience(title, str(m.get("jobLevel"))),
                    minSal, maxSal, currency,
                    skills,
                    makeSummary(excerpt.isEmpty() ? desc : excerpt, title + " at " + company),
                    desc.isEmpty() ? excerpt : desc,
                    url
            ));
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    List<ExternalJobRecord> fetchArbeitnow() {
        Map<String, Object> body = restClient.get().uri(ARBEITNOW_URL).retrieve().body(Map.class);
        if (body == null || !(body.get("data") instanceof List<?> rawList)) return List.of();
        List<ExternalJobRecord> out = new ArrayList<>();
        for (Object item : rawList) {
            if (out.size() >= perSourceLimit) break;
            if (!(item instanceof Map<?, ?> m)) continue;
            String slug = str(m.get("slug"));
            String title = str(m.get("title"));
            String url = str(m.get("url"));
            if (slug.isEmpty() || title.isEmpty() || url.isEmpty()) continue;

            String company = fallback(str(m.get("company_name")), "Hiring Company");
            boolean isRemote = Boolean.TRUE.equals(m.get("remote"));
            String loc = fallback(str(m.get("location")), isRemote ? "Remote" : "Europe / Global");
            String tags = joinList(m.get("tags"), 8);
            String jobTypes = joinList(m.get("job_types"), 2);
            String desc = cleanHtml(str(m.get("description")));

            WorkMode mode = isRemote ? WorkMode.REMOTE
                    : (loc.toLowerCase(Locale.ROOT).contains("hybrid") ? WorkMode.HYBRID : WorkMode.ONSITE);

            out.add(new ExternalJobRecord(
                    "ARBEITNOW", slug, title, company,
                    normalizeCategory(tags, title),
                    truncate(loc, 120),
                    mode,
                    parseEmploymentType(jobTypes),
                    inferExperience(title, ""),
                    null, null, "EUR",
                    tags.isEmpty() ? "General" : tags,
                    makeSummary(desc, title + " at " + company),
                    desc.isEmpty() ? title + " at " + company : desc,
                    url
            ));
        }
        return out;
    }

    static String normalizeCategory(String raw, String title) {
        String text = ((raw == null ? "" : raw) + " " + (title == null ? "" : title)).toLowerCase(Locale.ROOT);
        if (containsAny(text, "security", "cyber", "infosec", "pentest")) return "Security Engineering";
        if (containsAny(text, "devops", "sre", "site reliability", "cloud", "kubernetes", "infrastructure", "platform engineer")) return "Cloud & DevOps";
        if (containsAny(text, "data", "analytics", "machine learning", "ai ", "ml ", "scientist", "bi ")) return "Data & AI";
        if (containsAny(text, "qa", "quality assurance", "test engineer", "automation test", "sdet")) return "QA & Testing";
        if (containsAny(text, "software", "developer", "engineer", "backend", "frontend", "full-stack", "fullstack", "java", "react", "python", "node", "mobile", "ios", "android")) return "Software Engineering";
        if (containsAny(text, "design", "ui", "ux", "graphic", "creative", "brand", "illustrator", "video")) return "Design & Creative";
        if (containsAny(text, "product manager", "product owner", "product management")) return "Product Management";
        if (containsAny(text, "marketing", "seo", "growth", "social media", "demand gen", "campaign")) return "Marketing & Growth";
        if (containsAny(text, "sales", "account executive", "business development", "bdr", "sdr", "partnerships")) return "Sales & Business";
        if (containsAny(text, "support", "customer success", "helpdesk", "client service")) return "Customer Support";
        if (containsAny(text, "finance", "accounting", "legal", "counsel", "audit", "tax", "compliance", "controller")) return "Finance & Legal";
        if (containsAny(text, "hr", "human resources", "recruiter", "talent", "people ops", "payroll")) return "Human Resources";
        if (containsAny(text, "writing", "writer", "content", "editor", "copywriter", "documentation")) return "Writing & Content";
        if (containsAny(text, "operations", "project manager", "program manager", "admin", "assistant", "coordinator", "logistics", "consultant")) return "Operations & Admin";
        return "General & Other";
    }

    static String cleanHtml(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String s = BLOCK_TAGS.matcher(raw).replaceAll("\n");
        s = ANY_TAG.matcher(s).replaceAll(" ");
        s = s.replace("&nbsp;", " ")
             .replace("&amp;", "&")
             .replace("&lt;", "<")
             .replace("&gt;", ">")
             .replace("&quot;", "\"")
             .replace("&#39;", "'")
             .replace("&#x27;", "'")
             .replace("&rsquo;", "'")
             .replace("&lsquo;", "'")
             .replace("&rdquo;", "\"")
             .replace("&ldquo;", "\"")
             .replace("&ndash;", "–")
             .replace("&mdash;", "—");
        Matcher m = NUMERIC_ENTITY.matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            try {
                int cp = Integer.parseInt(m.group(1));
                m.appendReplacement(sb, Matcher.quoteReplacement(new String(Character.toChars(cp))));
            } catch (Exception ignored) {
                m.appendReplacement(sb, "");
            }
        }
        m.appendTail(sb);
        s = MULTI_SPACE.matcher(sb.toString()).replaceAll(" ");
        s = MULTI_NEWLINE.matcher(s).replaceAll("\n\n");
        return s.trim();
    }

    private static String makeSummary(String text, String fallback) {
        if (text == null || text.isBlank()) return fallback;
        String single = text.replaceAll("\\s+", " ").trim();
        return single.length() <= 210 ? single : single.substring(0, 207).trim() + "...";
    }

    private static EmploymentType parseEmploymentType(String raw) {
        String s = raw == null ? "" : raw.toLowerCase(Locale.ROOT);
        if (s.contains("intern") || s.contains("werkstudent")) return EmploymentType.INTERNSHIP;
        if (s.contains("part")) return EmploymentType.PART_TIME;
        if (s.contains("contract") || s.contains("freelance") || s.contains("temp")) return EmploymentType.CONTRACT;
        return EmploymentType.FULL_TIME;
    }

    private static ExperienceLevel inferExperience(String title, String levelHint) {
        String s = ((title == null ? "" : title) + " " + (levelHint == null ? "" : levelHint)).toLowerCase(Locale.ROOT);
        if (containsAny(s, "principal", "staff", "lead", "director", "head of", "vp ", "architect", "manager")) return ExperienceLevel.LEAD;
        if (containsAny(s, "senior", "sr.", "sr ", "iii")) return ExperienceLevel.SENIOR;
        if (containsAny(s, "intern", "junior", "jr.", "jr ", "entry", "graduate", "trainee", "apprentice")) return ExperienceLevel.ENTRY;
        return ExperienceLevel.MID;
    }

    private static boolean containsAny(String text, String... needles) {
        for (String n : needles) {
            String trimmed = n.trim();
            if (trimmed.length() <= 3 && !trimmed.contains(" ")) {
                if (Pattern.compile("\\b" + Pattern.quote(trimmed) + "\\b").matcher(text).find()) return true;
            } else {
                if (text.contains(n)) return true;
            }
        }
        return false;
    }

    private static boolean isSafeHttpUrl(String url) {
        String lower = url.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private static String fallback(String s, String fb) {
        return (s == null || s.isBlank()) ? fb : s;
    }

    private static String joinList(Object o, int max) {
        if (!(o instanceof List<?> list)) return "";
        List<String> parts = new ArrayList<>();
        for (Object el : list) {
            if (parts.size() >= max) break;
            String v = el == null ? "" : el.toString().trim();
            if (!v.isEmpty()) parts.add(v);
        }
        return String.join(", ", parts);
    }

    private static Integer intOrNull(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) {
            int val = n.intValue();
            return val > 0 ? val : null;
        }
        try {
            int val = (int) Double.parseDouble(o.toString().trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }
}
