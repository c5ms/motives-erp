package com.motiveschina.erp.domain.purchase.contract;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanPurpose;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class PurchaseContractFilter implements DomainFilter<PurchaseContract> {

    private Long supplierId;
    private Long customerId;
    private MaterialCategory materialCategory;
    private MaterialSource materialSource;
    private MaterialPlanPurpose purpose;
    private Long companyProfileId;
    private PurchaseContractStatus status;
    private PurchaseContractSettlementStatus settlementStatus;
    private String no;

    @Override
    public Specification<PurchaseContract> toSpec() {
        return Specifications.query(PurchaseContract.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(materialCategory), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.materialCategory), materialCategory))
            .and(Objects.nonNull(materialSource), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.materialSource), materialSource))
            .and(Objects.nonNull(purpose), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.purpose), purpose))
            .and(Objects.nonNull(companyProfileId), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.companyProfile).get("id"), companyProfileId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.status), status))
            .and(Objects.nonNull(settlementStatus), (root, query, builder) -> builder.equal(root.get(PurchaseContract.Fields.settlementStatus), settlementStatus))
            .and(StringUtils.isNotBlank(no), (root, query, builder) -> builder.like(root.get(PurchaseContract.Fields.no).as(String.class), "%" + no + "%"))
            .getSpec();
    }
}

