package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class InventoryTransferOrderFilter implements DomainFilter<InventoryTransferOrder> {

    private String no;
    private String styleNo;
    private InventoryTransferOrderBizType type;
    private Long sourceFactoryId;
    private Long targetFactoryId;
    private InventoryTransferOrderStatus status;

    @Override
    public Specification<InventoryTransferOrder> toSpec() {
        return Specifications.query(InventoryTransferOrder.class)
            .and(StringUtils.isNotBlank(no), (root, query, builder) ->
                builder.like(root.get(InventoryTransferOrder.Fields.no).as(String.class), "%" + no + "%"))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) ->
                builder.like(root.get(InventoryTransferOrder.Fields.styleNo), "%" + styleNo + "%"))
            .and(Objects.nonNull(type), (root, query, builder) ->
                builder.equal(root.get(InventoryTransferOrder.Fields.type), type))
            .and(Objects.nonNull(sourceFactoryId), (root, query, builder) ->
                builder.equal(root.get(InventoryTransferOrder.Fields.sourceLocation).get("factory").get("id"), sourceFactoryId))
            .and(Objects.nonNull(targetFactoryId), (root, query, builder) ->
                builder.equal(root.get(InventoryTransferOrder.Fields.targetLocation).get("factory").get("id"), targetFactoryId))
            .and(Objects.nonNull(status), (root, query, builder) ->
                builder.equal(root.get(InventoryTransferOrder.Fields.status), status))
            .getSpec();
    }
}
