package com.javahire.service;

import com.javahire.domain.*;
import com.javahire.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Populates realistic Java engineering companies, jobs, users, and applications
 * when the database is empty. Disable in production via {@code APP_SEED_DEMO_DATA=false}.
 */
@Component
public class SeedDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataInitializer.class);

    // Minimal valid PDF header payload used only for seeded sample resumes
    private static final byte[] SAMPLE_PDF_BYTES = (
            "%PDF-1.4\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n" +
            "2 0 obj << /Type /Pages /Kids [] /Count 0 >> endobj\n" +
            "trailer << /Root 1 0 R >>\n%%EOF\n"
    ).getBytes(StandardCharsets.US_ASCII);

    private final boolean seedEnabled;
    private final String adminInitialPassword;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResumeStorageService resumeStorageService;

    public SeedDataInitializer(@Value("${app.seed-demo-data:true}") boolean seedEnabled,
                               @Value("${ADMIN_INITIAL_PASSWORD:Admin@123}") String adminInitialPassword,
                               UserRepository userRepository,
                               CompanyRepository companyRepository,
                               JobRepository jobRepository,
                               JobApplicationRepository applicationRepository,
                               SavedJobRepository savedJobRepository,
                               AuditLogRepository auditLogRepository,
                               PasswordEncoder passwordEncoder,
                               ResumeStorageService resumeStorageService) {
        this.seedEnabled = seedEnabled;
        this.adminInitialPassword = adminInitialPassword;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.savedJobRepository = savedJobRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.resumeStorageService = resumeStorageService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }
        log.info("Seeding JavaHire demo data...");

        User admin = userRepository.save(new User("admin@javahire.dev", passwordEncoder.encode(adminInitialPassword), "Surya Admin", Role.ADMIN));
        admin.setHeadline("Platform Administrator");
        admin.setLocation("Bengaluru, IN");

        User rec1 = createRecruiter("recruiter@cloudscale.dev", "Maya Chen", "CloudScale Systems", "Cloud Infrastructure",
                "201–500", "https://cloudscale.example.com", "San Francisco, CA",
                "Distributed cloud compute and observability platform built on Java 25, Spring Boot, and Kubernetes.", true);
        User rec2 = createRecruiter("hiring@finledger.dev", "Daniel Brooks", "FinLedger Labs", "FinTech & Payments",
                "51–200", "https://finledger.example.com", "London, UK",
                "Real-time settlement ledger handling millions of low-latency JVM transactions daily.", true);
        User rec3 = createRecruiter("talent@vergeai.dev", "Ananya Rao", "Verge Dataworks", "Data & Analytics",
                "501–1,000", "https://vergedata.example.com", "Bengaluru, IN",
                "Event-driven streaming analytics built with Apache Kafka, Flink, and modern Java microservices.", true);

        Company cloudScale = companyRepository.findByOwner(rec1).orElseThrow();
        Company finLedger = companyRepository.findByOwner(rec2).orElseThrow();
        Company verge = companyRepository.findByOwner(rec3).orElseThrow();

        User seeker1 = new User("alex.dev@javahire.dev", passwordEncoder.encode("Seeker@123"), "Alex Rivera", Role.SEEKER);
        seeker1.setHeadline("Senior Java & Spring Boot Engineer");
        seeker1.setLocation("Austin, TX (Remote)");
        seeker1.setSkills("Java 25, Spring Boot, Virtual Threads, PostgreSQL, Kafka, Docker");
        seeker1.setBio("6+ years designing resilient backend APIs, high-throughput event pipelines, and production Kubernetes services.");
        seeker1.setPortfolioUrl("https://github.com/example-alex");
        var alexResume = resumeStorageService.storeBytes("Alex_Rivera_Resume.pdf", SAMPLE_PDF_BYTES);
        seeker1.setDefaultResumeKey(alexResume.storageKey());
        seeker1.setDefaultResumeName(alexResume.originalFilename());
        seeker1 = userRepository.save(seeker1);

        User seeker2 = new User("priya.java@javahire.dev", passwordEncoder.encode("Seeker@123"), "Priya Nair", Role.SEEKER);
        seeker2.setHeadline("Full-Stack Java Developer");
        seeker2.setLocation("Bengaluru, IN");
        seeker2.setSkills("Java 21, Spring Security, Thymeleaf, REST APIs, Redis, AWS");
        seeker2.setBio("Focused on accessible web architecture, clean SQL schemas, and automated CI/CD delivery.");
        var priyaResume = resumeStorageService.storeBytes("Priya_Nair_CV.pdf", SAMPLE_PDF_BYTES);
        seeker2.setDefaultResumeKey(priyaResume.storageKey());
        seeker2.setDefaultResumeName(priyaResume.originalFilename());
        seeker2 = userRepository.save(seeker2);

        Job j1 = saveJob(cloudScale, rec1, "Staff Java Backend Engineer (Virtual Threads)", "Backend Engineering",
                "Remote (Global)", WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.LEAD,
                165000, 210000, "USD", "Java 25, Spring Boot, Virtual Threads, PostgreSQL, gRPC",
                "Lead our core control-plane services scaling to 200k+ concurrent connections using Java 25 Virtual Threads.",
                JobStatus.OPEN, true, 48);

        Job j2 = saveJob(finLedger, rec2, "Senior Payments Platform Engineer", "Backend Engineering",
                "London, UK", WorkMode.HYBRID, EmploymentType.FULL_TIME, ExperienceLevel.SENIOR,
                95000, 125000, "GBP", "Java 21, Spring Boot, Kafka, PostgreSQL, Flyway",
                "Architect idempotent real-time ledger workflows, clearing APIs, and strict audit-trail guarantees.",
                JobStatus.OPEN, true, 42);

        Job j3 = saveJob(verge, rec3, "Full-Stack Java Developer (Spring + Thymeleaf)", "Full-Stack Java",
                "Bengaluru, IN", WorkMode.HYBRID, EmploymentType.FULL_TIME, ExperienceLevel.MID,
                1800000, 2600000, "INR", "Java 21, Spring Boot, Thymeleaf, Spring Security, SQL",
                "Build customer-facing analytics portals end-to-end with server-rendered Java and clean REST endpoints.",
                JobStatus.OPEN, true, 60);

        Job j4 = saveJob(cloudScale, rec1, "Cloud Platform & Kubernetes Engineer", "Cloud & DevOps",
                "San Francisco, CA", WorkMode.HYBRID, EmploymentType.FULL_TIME, ExperienceLevel.SENIOR,
                155000, 190000, "USD", "Kubernetes, Docker, Terraform, Java, OpenTelemetry",
                "Own multi-region container orchestration, JVM memory profiling, and zero-downtime release pipelines.",
                JobStatus.OPEN, true, 35);

        saveJob(verge, rec3, "Data Streaming Engineer (Kafka & Flink)", "Data Engineering",
                "Remote (APAC/EU)", WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.SENIOR,
                135000, 170000, "USD", "Apache Flink, Kafka, Java, Iceberg, Kubernetes",
                "Design stateful streaming pipelines processing 5B+ daily telemetry events with sub-second SLA.",
                JobStatus.OPEN, false, 50);

        saveJob(finLedger, rec2, "Application Security Engineer (JVM)", "Security Engineering",
                "Remote (EU/UK)", WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.SENIOR,
                90000, 118000, "EUR", "Spring Security, OAuth2, OIDC, Threat Modeling, Java",
                "Harden authentication, fine-grained RBAC, and cryptographic signing across our banking platform.",
                JobStatus.OPEN, false, 30);

        saveJob(cloudScale, rec1, "Principal Solutions Architect", "Architecture & Lead",
                "New York, NY", WorkMode.HYBRID, EmploymentType.FULL_TIME, ExperienceLevel.LEAD,
                185000, 230000, "USD", "Distributed Systems, Java, Event Sourcing, AWS, Architecture",
                "Partner with enterprise engineering teams to design high-availability JVM migrations.",
                JobStatus.OPEN, true, 75);

        saveJob(verge, rec3, "Java Backend Engineering Intern (Summer)", "Backend Engineering",
                "Bengaluru, IN", WorkMode.ONSITE, EmploymentType.INTERNSHIP, ExperienceLevel.ENTRY,
                480000, 600000, "INR", "Java, Spring Boot, SQL, Git, JUnit 5",
                "Hands-on 6-month engineering internship building REST services with mentorship from staff engineers.",
                JobStatus.OPEN, false, 28);

        saveJob(finLedger, rec2, "QA Automation Engineer (Java & Playwright)", "QA & Automation",
                "London, UK", WorkMode.HYBRID, EmploymentType.CONTRACT, ExperienceLevel.MID,
                70000, 88000, "GBP", "Java, JUnit 5, Testcontainers, Playwright, CI/CD",
                "Build reliable API and end-to-end regression suites running inside GitHub Actions on every PR.",
                JobStatus.OPEN, false, 21);

        saveJob(cloudScale, rec1, "Site Reliability Engineer (Observability)", "Platform & SRE",
                "Austin, TX", WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.MID,
                128000, 158000, "USD", "Micrometer, Prometheus, Grafana, Java, Actuator, Linux",
                "Keep our global JVM fleet fast and predictable with SLO alerting and latency tracing.",
                JobStatus.OPEN, false, 45);

        // One pending moderation job so Admin Moderation Queue is immediately actionable
        saveJob(finLedger, rec2, "Distributed Ledger Core Developer", "Backend Engineering",
                "Remote (EU)", WorkMode.REMOTE, EmploymentType.FULL_TIME, ExperienceLevel.MID,
                82000, 105000, "EUR", "Java 25, Records, PostgreSQL, Spring Data JPA",
                "Pending review role focused on clean double-entry accounting engines and zero-allocation parsing.",
                JobStatus.PENDING_APPROVAL, false, 60);

        // Seed applications and saved jobs
        JobApplication a1 = new JobApplication(j1, seeker1,
                "I recently led our migration from thread-pool servlet handlers to Java virtual threads, cutting p99 latency by 42%.",
                alexResume.storageKey(), alexResume.originalFilename());
        a1.setStatus(ApplicationStatus.INTERVIEW);
        a1.setRecruiterNotes("Strong systems background. Panel interview scheduled.");
        a1.setInterviewAt(Instant.now().plus(3, ChronoUnit.DAYS));
        applicationRepository.save(a1);

        JobApplication a2 = new JobApplication(j2, seeker1,
                "Excited to contribute idempotent payment workflow experience and PostgreSQL tuning.",
                alexResume.storageKey(), alexResume.originalFilename());
        a2.setStatus(ApplicationStatus.SHORTLISTED);
        applicationRepository.save(a2);

        JobApplication a3 = new JobApplication(j3, seeker2,
                "I love shipping fast, accessible server-rendered Spring Boot + Thymeleaf applications.",
                priyaResume.storageKey(), priyaResume.originalFilename());
        a3.setStatus(ApplicationStatus.SUBMITTED);
        applicationRepository.save(a3);

        savedJobRepository.save(new SavedJob(seeker1, j4));
        savedJobRepository.save(new SavedJob(seeker2, j1));

        auditLogRepository.save(new AuditLog(admin.getEmail(), "SYSTEM_SEEDED", "PORTAL", null,
                "Initialized JavaHire with 3 verified companies, 11 jobs, and sample hiring pipelines.", Instant.now()));

        log.info("Seeded JavaHire demo data successfully.");
    }

    private User createRecruiter(String email, String fullName, String companyName, String industry,
                                 String sizeBand, String website, String location, String description, boolean verified) {
        User u = userRepository.save(new User(email, passwordEncoder.encode("Recruiter@123"), fullName, Role.RECRUITER));
        u.setLocation(location);
        Company c = new Company(u, companyName, industry);
        c.setSizeBand(sizeBand);
        c.setWebsite(website);
        c.setLocation(location);
        c.setDescription(description);
        c.setVerified(verified);
        companyRepository.save(c);
        return u;
    }

    private Job saveJob(Company company, User poster, String title, String category, String location,
                        WorkMode mode, EmploymentType type, ExperienceLevel level,
                        int min, int max, String currency, String skills, String summary,
                        JobStatus status, boolean featured, int expiresDays) {
        Job j = new Job(company, poster, title, category, location, mode, type, level, skills, summary,
                summary + "\n\nYou will collaborate closely with product, platform, and security teams to design, build, test, and operate mission-critical Java services with high observability and zero-downtime deployments. We value clear written communication, thorough automated tests, and pragmatic engineering trade-offs.");
        j.setSalaryMin(min);
        j.setSalaryMax(max);
        j.setCurrency(currency);
        j.setResponsibilities("- Design and deliver resilient APIs and background processors using modern Java\n- Participate in architecture reviews, code reviews, and production on-call rotations\n- Optimize SQL queries, JVM memory usage, and container startup times\n- Mentor engineers and document key technical decisions");
        j.setRequirements("- Solid proficiency in Java 21/25, Spring Boot, and relational databases (PostgreSQL)\n- Experience writing automated unit and integration tests with JUnit 5\n- Familiarity with Docker, CI/CD pipelines, and observability metrics\n- Strong sense of ownership for security, reliability, and performance");
        j.setBenefits("- Flexible work schedule and generous remote-first stipend\n- Annual conference & Java certification learning budget\n- Comprehensive health coverage and equity participation\n- Modern hardware setup of your choice");
        j.setStatus(status);
        j.setFeatured(featured);
        j.setExpiresAt(LocalDate.now().plusDays(expiresDays));
        return jobRepository.save(j);
    }
}
