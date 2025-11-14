package com.motiveschina.erp.framework.core;

import com.motiveschina.erp.framework.security.SecurityUtils;
import jakarta.annotation.Nonnull;
import lombok.NonNull;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;

import java.time.LocalDate;
import java.time.temporal.TemporalAccessor;
import java.util.Optional;

public class DomainAuditorAware implements AuditorAware<Long>, DateTimeProvider {

    @Override
    @NonNull
    public Optional<Long> getCurrentAuditor() {
        return Optional.of(SecurityUtils.getCurrentSubject().getUserId());
    }

    @Override
    @Nonnull
    public Optional<TemporalAccessor> getNow() {
        return Optional.of(LocalDate.now());
    }

}
