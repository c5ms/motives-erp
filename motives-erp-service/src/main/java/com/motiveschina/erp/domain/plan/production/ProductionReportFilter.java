package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class ProductionReportFilter implements DomainFilter<ProductionReport> {

    private Long planId;
    private Long salesOrderId;
    private Long contractId;
    private Long customerId;
    private String styleNo;
    private LocalDate reportDateFrom;
    private LocalDate reportDateTo;

    @Override
    public Specification<ProductionReport> toSpec() {
        return Specifications.query(ProductionReport.class)
            .and(Objects.nonNull(planId), (root, query, builder) -> builder.equal(root.get(ProductionReport.Fields.plan).get("id"), planId))
            .and(Objects.nonNull(salesOrderId), (root, query, builder) -> builder.equal(root.get(ProductionReport.Fields.salesOrderId), salesOrderId))
            .and(Objects.nonNull(contractId), (root, query, builder) -> builder.equal(root.get(ProductionReport.Fields.contractId), contractId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(ProductionReport.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(styleNo), (root, query, builder) -> builder.equal(root.get(ProductionReport.Fields.styleNo), styleNo))
            .and(Objects.nonNull(reportDateFrom), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(ProductionReport.Fields.reportDate), reportDateFrom))
            .and(Objects.nonNull(reportDateTo), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(ProductionReport.Fields.reportDate), reportDateTo))
            .getSpec();
    }
}