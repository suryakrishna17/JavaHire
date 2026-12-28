package com.javahire.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight, zero-dependency per-IP fixed-window rate limiter to protect auth endpoints
 * (BCrypt CPU exhaustion / credential stuffing), external job sync, and REST APIs.
 */
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000L;
    private static final int AUTH_LIMIT = 20;
    private static final int SYNC_LIMIT = 6;
    private static final int API_LIMIT = 120;
    private static final int MAX_BUCKETS = 10_000;

    private final Map<String, Window> buckets = new ConcurrentHashMap<>();

    private static final class Window {
        volatile long windowStartMs;
        final AtomicInteger count = new AtomicInteger(0);

        Window(long startMs) {
            this.windowStartMs = startMs;
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String path = req.getRequestURI();
        String method = req.getMethod();

        int limit = resolveLimit(method, path);
        if (limit <= 0) {
            chain.doFilter(req, res);
            return;
        }

        String bucketKey = bucketCategory(path) + ":" + extractClientIp(req);
        if (isRateLimited(bucketKey, limit, System.currentTimeMillis())) {
            res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            res.setHeader("Retry-After", "60");
            if (path.startsWith("/api/")) {
                res.setContentType("application/problem+json;charset=UTF-8");
                res.getWriter().write("{\"status\":429,\"title\":\"Too Many Requests\",\"detail\":\"Rate limit exceeded. Please retry in a minute.\"}");
            } else {
                res.setContentType("text/plain;charset=UTF-8");
                res.getWriter().write("Too many requests. Please wait a minute and try again.");
            }
            return;
        }
        chain.doFilter(req, res);
    }

    int resolveLimit(String method, String path) {
        if ("POST".equalsIgnoreCase(method) && (
                "/login".equals(path) || "/register".equals(path) || "/api/v1/auth/register".equals(path))) {
            return AUTH_LIMIT;
        }
        if ("POST".equalsIgnoreCase(method) && (
                "/admin/jobs/sync".equals(path) || "/api/v1/admin/sync-external-jobs".equals(path))) {
            return SYNC_LIMIT;
        }
        if (path.startsWith("/api/")) {
            return API_LIMIT;
        }
        return 0;
    }

    private static String bucketCategory(String path) {
        if (path.contains("sync")) return "sync";
        if ("/login".equals(path) || "/register".equals(path) || "/api/v1/auth/register".equals(path)) return "auth";
        return "api";
    }

    boolean isRateLimited(String key, int limit, long nowMs) {
        if (buckets.size() > MAX_BUCKETS) {
            buckets.entrySet().removeIf(e -> nowMs - e.getValue().windowStartMs > WINDOW_MS);
        }
        Window w = buckets.computeIfAbsent(key, k -> new Window(nowMs));
        synchronized (w) {
            if (nowMs - w.windowStartMs >= WINDOW_MS) {
                w.windowStartMs = nowMs;
                w.count.set(0);
            }
            return w.count.incrementAndGet() > limit;
        }
    }

    private static String extractClientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            if (!first.isEmpty() && first.length() <= 64) {
                return first;
            }
        }
        return req.getRemoteAddr() == null ? "unknown" : req.getRemoteAddr();
    }
}
