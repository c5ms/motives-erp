package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class SalesOrderFilter implements DomainFilter<SalesOrder> {

    private String orderNo;
    private String styleNo;
    private String customerOrderNo;
    private Long customerId;
    private SalesOrderType orderType;
    private SalesOrderStatus status;

    @Override
    public Specification<SalesOrder> toSpec() {
        return Specifications.query(SalesOrder.class)
            .and(StringUtils.isNotBlank(orderNo),
                (root, query, builder) -> builder.like(root.get("orderNo").as(String.class), "%" + orderNo + "%"))
            .and(StringUtils.isNotBlank(styleNo),
                (root, query, builder) -> builder.like(root.get("styleNo"), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(customerOrderNo),
                (root, query, builder) -> builder.like(root.get("customerOrderNo"), "%" + customerOrderNo + "%"))
            .and(Objects.nonNull(customerId),
                (root, query, builder) -> builder.equal(root.get("customer").get("id"), customerId))
            .and(Objects.nonNull(orderType),
                (root, query, builder) -> builder.equal(root.get("orderType"), orderType))
            .and(Objects.nonNull(status),
                (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}

