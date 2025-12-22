package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialDeliveryNotesFilter implements DomainFilter<MaterialDeliveryNotes> {

    private Long materialPurchaseOrderId;
    private MaterialDeliveryNotesStatus status;
    private MaterialDeliveryProgress deliveryProgress;

    @Override
    public Specification<MaterialDeliveryNotes> toSpec() {
        return Specifications.query(MaterialDeliveryNotes.class)
            .and(Objects.nonNull(materialPurchaseOrderId), (root, query, builder) -> builder.equal(root.get(MaterialDeliveryNotes.Fields.materialPurchaseOrder).get("id"), materialPurchaseOrderId))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get(MaterialDeliveryNotes.Fields.status), status))
            .and(Objects.nonNull(deliveryProgress), (root, query, builder) -> builder.equal(root.get(MaterialDeliveryNotes.Fields.deliveryProgress), deliveryProgress))
            .getSpec();
    }
}

