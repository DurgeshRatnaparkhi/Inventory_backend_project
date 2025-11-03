package com.inventry.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.lang.NonNull;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {

    // Thread-safe per-request storage
    private static final ThreadLocal<String> currentAuditor = new ThreadLocal<>();

    public static void setAuditor(String auditor) {
        currentAuditor.set(auditor);
    }

    public static void clear() {
        currentAuditor.remove();
    }

    @Override
    @NonNull
    public Optional<String> getCurrentAuditor() {
        return Optional.ofNullable(currentAuditor.get()).or(() -> Optional.of("unknown@company.com"));
    }
}
