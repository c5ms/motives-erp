package com.motiveschina.erp.domain.financial;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Objects;

@Getter
@Builder
public class SettlementRequestFilter implements DomainFilter<SettlementRequest> {

    private Long purchaseId;

    private String purchaseContractNo;

    private Long productionId;

    private String productionContractNo;

    private Long deliveryId;

    private List<SettlementRequestBizType> type;

    private SettlementRequestStatus status;

    @Override
    public Specification<SettlementRequest> toSpec() {
        return Specifications.query(SettlementRequest.class)
            .and(Objects.nonNull(purchaseId), (root, query, builder) -> builder.equal(root.get(SettlementRequest.Fields.purchaseId), purchaseId))
            .and(StringUtils.isNotBlank(purchaseContractNo), (root, query, builder) -> builder.like(root.get(SettlementRequest.Fields.purchaseContractNo), "%" + purchaseContractNo + "%"))
            .and(Objects.nonNull(productionId), (root, query, builder) -> builder.equal(root.get(SettlementRequest.Fields.productionId), productionId))
            .and(StringUtils.isNotBlank(productionContractNo), (root, query, builder) -> builder.like(root.get(SettlementRequest.Fields.productionContractNo), "%" + productionContractNo + "%"))
            .and(Objects.nonNull(deliveryId), (root, query, builder) -> builder.equal(root.get(SettlementRequest.Fields.deliveryId), deliveryId))
            .and(CollectionUtils.isNotEmpty(type), (root, query, builder) -> root.get(SettlementRequest.Fields.type).in(type))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(SettlementRequest.Fields.status), status))
            .getSpec();
    }
}
