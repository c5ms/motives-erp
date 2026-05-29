package com.motiveschina.erp.framework.core;

import jakarta.annotation.Nonnull;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.TemporalAccessor;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DomainAuditorAware implements AuditorAware<Long>, DateTimeProvider {

    private final TraceUserReader traceUserReader;

    @Override
    @NonNull
    public Optional<Long> getCurrentAuditor() {
        return Optional.of(traceUserReader.getTraceUser().getId());
    }

    @Override
    @Nonnull
    public Optional<TemporalAccessor> getNow() {
        return Optional.of(LocalDate.now());
    }

}
