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
public final class FactoryFilter implements DomainFilter<Factory> {

    private String name;
    private String shortName;
    private String country;
    private String region;
    private String type;
    private Boolean isOversea;
    private Boolean importExportRight;
    private PartnerStatus status;

    public Specification<Factory> toSpec() {
        return Specifications.query(Factory.class)
            .and(StringUtils.isNotBlank(this.name), (root, query, builder) -> builder.like(root.get("name"), "%" + this.name + "%"))
            .and(StringUtils.isNotBlank(this.shortName), (root, query, builder) -> builder.like(root.get("shortName"), "%" + this.shortName + "%"))
            .and(StringUtils.isNotBlank(this.country), (root, query, builder) -> builder.equal(root.get("country"), this.country))
            .and(StringUtils.isNotBlank(this.region), (root, query, builder) -> builder.like(root.get("region"), "%" + this.region + "%"))
            .and(StringUtils.isNotBlank(this.type), (root, query, builder) -> builder.equal(root.get("type"), this.type))
            .and(Objects.nonNull(this.isOversea), (root, query, builder) -> builder.equal(root.get("isOversea"), this.isOversea))
            .and(Objects.nonNull(this.importExportRight), (root, query, builder) -> builder.equal(root.get("importExportRight"), this.importExportRight))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

