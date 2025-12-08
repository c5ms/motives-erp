package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class PurchaseOrderFilter implements DomainFilter<PurchaseOrder> {

    private String orderNo;
    private MaterialCategory materialCategory;
    private PurchaseOrderItemType type;
    private PurchaseOrderStatus status;
    private Long customerId;
    private String styleNo;

    @Override
    public Specification<PurchaseOrder> toSpec() {
        return Specifications.query(PurchaseOrder.class)
            .and(StringUtils.isNotBlank(orderNo), (root, query, builder) -> builder.like(root.get("no").as(String.class), "%" + orderNo + "%"))
            .and(Objects.nonNull(materialCategory), (root, query, builder) -> builder.equal(root.get("materialCategory"), materialCategory))
            .and(Objects.nonNull(type), (root, query, builder) -> builder.equal(root.get("type"), type))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get("status"), status))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.join("customer").get("id"), this.customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get("styleNo"), "%" + this.styleNo + "%"))
            .getSpec();
    }
}
