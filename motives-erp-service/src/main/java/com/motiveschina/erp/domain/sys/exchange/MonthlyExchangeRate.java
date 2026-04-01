package com.motiveschina.erp.domain.sys.exchange;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "sys_monthly_exchange_rate",
    uniqueConstraints = @UniqueConstraint(columnNames = {"year", "month", "currency"})
)
@Getter
@Setter
@FieldNameConstants
public class MonthlyExchangeRate extends AbstractDomainRoot {

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "currency", length = 20, nullable = false)
    private String currency;

    @Column(name = "rate", precision = 16, scale = 6, nullable = false)
    private BigDecimal rate;

    @Column(name = "maintained_by", length = 100)
    private String maintainedBy;

    @Column(name = "maintained_at")
    private LocalDateTime maintainedAt;
}
