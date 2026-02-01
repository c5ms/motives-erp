package com.motiveschina.erp.domain.material.contract;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialPurchaseContractFilter implements DomainFilter<MaterialPurchaseContract> {

    private Long supplierId;
    private Long customerId;
    private MaterialCategory materialCategory;
    private MaterialSource materialSource;
    private MaterialRequestPurpose purpose;
    private Long companyProfileId;
    private MaterialPurchaseContractStatus status;
    private MaterialPurchaseContractSettlementStatus settlementStatus;
    private String no;

    @Override
    public Specification<MaterialPurchaseContract> toSpec() {
        return Specifications.query(MaterialPurchaseContract.class)
            .and(Objects.nonNull(supplierId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.customer).get("id"), customerId))
            .and(Objects.nonNull(materialCategory), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.materialCategory), materialCategory))
            .and(Objects.nonNull(materialSource), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.materialSource), materialSource))
            .and(Objects.nonNull(purpose), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.purpose), purpose))
            .and(Objects.nonNull(companyProfileId), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.companyProfile).get("id"), companyProfileId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.status), status))
            .and(Objects.nonNull(settlementStatus), (root, query, builder) -> builder.equal(root.get(MaterialPurchaseContract.Fields.settlementStatus), settlementStatus))
            .and(StringUtils.isNotBlank(no), (root, query, builder) -> builder.like(root.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + no + "%"))
            .getSpec();
    }
}

