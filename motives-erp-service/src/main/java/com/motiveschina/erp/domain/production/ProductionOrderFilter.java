package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class ProductionOrderFilter implements DomainFilter<ProductionOrder> {

    private Long factoryId;
    private Long customerId;
    private String styleNo;
    private ProductionOrderStatus status;
    private ProductionContractStatus contractStatus;
    private String contractNo;

    @Override
    public Specification<ProductionOrder> toSpec() {
        return Specifications.query(ProductionOrder.class)
            .and(Objects.nonNull(factoryId), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.factory).get("id"), factoryId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.customer).get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get(ProductionOrder.Fields.styleNo), "%" + styleNo + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.status), status))
            .and(Objects.nonNull(contractStatus), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.contract).get(ProductionContract.Fields.status), contractStatus))
            .and(Objects.nonNull(contractNo), (root, query, builder) -> builder.equal(root.get(ProductionOrder.Fields.contract).get(ProductionContract.Fields.no), contractNo))
            .getSpec();
    }
}
