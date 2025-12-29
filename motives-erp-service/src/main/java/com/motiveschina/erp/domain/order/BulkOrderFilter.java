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
public final class BulkOrderFilter implements DomainFilter<BulkOrder> {

    private String no;
    private String styleNo;
    private String customerOrderNo;
    private Long customerId;
    private BulkOrderType orderType;
    private BulkOrderStatus status;

    @Override
    public Specification<BulkOrder> toSpec() {
        return Specifications.query(BulkOrder.class)
            .and(StringUtils.isNotBlank(no),
                (root, query, builder) -> builder.like(root.get("no").as(String.class), "%" + no + "%"))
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

