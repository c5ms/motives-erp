package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class SupplierFilter implements DomainFilter<Supplier> {

    private String name;
    private String shortName;
    private Boolean isFabric;
    private Boolean isAccessory;
    private String country;
    private String region;
    private String category;
    private String source;
    private String nature;
    private Boolean isGrsCertification;
    private Boolean isOversea;
    private PartnerStatus status;

    public Specification<Supplier> toSpec() {
        return Specifications.query(Supplier.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(StringUtils.isNotBlank(this.shortName), (root, query, builder) -> builder.like(root.get("shortName"), "%" + this.shortName + "%"))
            .and(Objects.nonNull(this.isFabric), (root, query, builder) -> builder.equal(root.get("isFabric"), this.isFabric))
            .and(Objects.nonNull(this.isAccessory), (root, query, builder) -> builder.equal(root.get("isAccessory"), this.isAccessory))
            .and(StringUtils.isNotBlank(this.country), (root, query, builder) -> builder.equal(root.get("country"), this.country))
            .and(StringUtils.isNotBlank(this.region), (root, query, builder) -> builder.like(root.get("region"), "%" + this.region + "%"))
            .and(StringUtils.isNotBlank(this.category), (root, query, builder) -> builder.equal(root.get("category"), this.category))
            .and(StringUtils.isNotBlank(this.source), (root, query, builder) -> builder.equal(root.get("source"), this.source))
            .and(StringUtils.isNotBlank(this.nature), (root, query, builder) -> builder.equal(root.get("nature"), this.nature))
            .and(Objects.nonNull(this.isGrsCertification), (root, query, builder) -> builder.equal(root.get("isGrsCertification"), this.isGrsCertification))
            .and(Objects.nonNull(this.isOversea), (root, query, builder) -> builder.equal(root.get("isOversea"), this.isOversea))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

