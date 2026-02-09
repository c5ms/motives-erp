package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public class ProductionStockOrderFilter implements DomainFilter<ProductionStockOrder> {

    private Long factoryId;
    private Long customerId;
    private String styleNo;
    private ProductionStockOrderStatus status;
    private Long bulkShipmentId;

    @Override
    public Specification<ProductionStockOrder> toSpec() {
        return Specifications.query(ProductionStockOrder.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionStockOrder.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(ProductionStockOrder.Fields.customer).get("id"), customerId))
            .and(styleNo != null && !styleNo.isBlank(), (root, query, builder) -> builder.like(root.get(ProductionStockOrder.Fields.styleNo), "%" + styleNo.trim() + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionStockOrder.Fields.status), status))
            .and(Objects.nonNull(bulkShipmentId), (root, query, builder) -> builder.equal(root.get(ProductionStockOrder.Fields.bulkShipmentId), bulkShipmentId))
            .getSpec();
    }
}

