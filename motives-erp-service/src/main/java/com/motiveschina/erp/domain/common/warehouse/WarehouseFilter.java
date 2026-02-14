package com.motiveschina.erp.domain.common.warehouse;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class WarehouseFilter implements DomainFilter<Warehouse> {

    private String name;
    private String shortName;
    private WarehouseType type;
    private Long factoryId;
    private Long forwarderId;
    private PartnerStatus status;

    public Specification<Warehouse> toSpec() {
        return Specifications.query(Warehouse.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get(Warehouse.Fields.name), "%" + this.name + "%"))
            .and(StringUtils.isNotBlank(this.shortName), (root, query, builder) -> builder.like(root.get(Warehouse.Fields.shortName), "%" + this.shortName + "%"))
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get(Warehouse.Fields.type), this.type))
            .and(Objects.nonNull(this.factoryId), (root, query, builder) -> builder.equal(root.get(Warehouse.Fields.factory).get("id"), this.factoryId))
            .and(Objects.nonNull(this.forwarderId), (root, query, builder) -> builder.equal(root.get(Warehouse.Fields.forwarder).get("id"), this.forwarderId))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get(Warehouse.Fields.status), this.status))
            .getSpec();
    }
}
