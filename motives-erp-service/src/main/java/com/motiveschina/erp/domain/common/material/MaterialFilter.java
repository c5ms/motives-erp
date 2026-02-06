package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialFilter implements DomainFilter<Material> {

    private String type;
    private Long supplierId;
    private Long customerId;
    private String supplierArticle;
    private String customerArticle;
    private String internalArticle;
    private String keyword;
    private MaterialStatus status;

    public Specification<Material> toSpec() {
        return Specifications.query(Material.class)
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get("type"), this.type))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get("supplier").get("id"), this.supplierId))
            .and(Objects.nonNull(this.customerId), (root, query, builder) -> builder.equal(root.get("customer").get("id"), this.customerId))
            .and(StringUtils.isNotBlank(this.supplierArticle), (root, query, builder) -> builder.like(root.get("supplierArticle"), "%" + this.supplierArticle + "%"))
            .and(StringUtils.isNotBlank(this.customerArticle), (root, query, builder) -> builder.like(root.get("customerArticle"), "%" + this.customerArticle + "%"))
            .and(StringUtils.isNotBlank(this.internalArticle), (root, query, builder) -> builder.like(root.get("internalArticle"), "%" + this.internalArticle + "%"))
            .and(StringUtils.isNotBlank(this.keyword), (root, query, builder) -> builder.or(
                builder.like(root.get("supplierArticle"), "%" + this.keyword + "%"),
                builder.like(root.get("internalArticle"), "%" + this.keyword + "%")
            ))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

