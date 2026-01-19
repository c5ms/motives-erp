package com.motiveschina.erp.domain.purchase.plan;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Builder
public final class MaterialScheduleFilter implements DomainFilter<MaterialSchedule> {

    private Long supplierId;
    private Long bulkOrderId;
    private String bulkOrderNo;
    private MaterialScheduleStatus status;
    private LocalDate deliveryDateFrom;
    private LocalDate deliveryDateTo;

    @Override
    public Specification<MaterialSchedule> toSpec() {
        return Specifications.query(MaterialSchedule.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(bulkOrderId), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.bulkOrderId), bulkOrderId))
            .and(StringUtils.isNotBlank(bulkOrderNo), (root, query, builder) -> {
                var bulkOrderSubquery = query.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(builder.equal(bulkOrderRoot.get("id"), root.get(MaterialSchedule.Fields.bulkOrderId)));
                return builder.like(bulkOrderSubquery, "%" + bulkOrderNo + "%");
            })
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialSchedule.Fields.status), status))
            .and(Objects.nonNull(deliveryDateFrom), (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(MaterialSchedule.Fields.deliveryDate), deliveryDateFrom))
            .and(Objects.nonNull(deliveryDateTo), (root, query, builder) -> builder.lessThanOrEqualTo(root.get(MaterialSchedule.Fields.deliveryDate), deliveryDateTo))
            .getSpec();
    }
}
