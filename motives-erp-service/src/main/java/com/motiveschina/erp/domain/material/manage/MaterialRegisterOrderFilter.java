package com.motiveschina.erp.domain.material.manage;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class MaterialRegisterOrderFilter implements DomainFilter<MaterialRegisterOrder> {

    private String type;
    private Long supplierId;
    private Long customerId;
    private String supplierArticle;
    private String internalArticle;
    private MaterialRegisterOrderStatus status;
    private MaterialCategory category;

    public Specification<MaterialRegisterOrder> toSpec() {
        return Specifications.query(MaterialRegisterOrder.class)
            .and(Objects.nonNull(this.type), (root, query, builder) -> builder.equal(root.get("type"), this.type))
            .and(Objects.nonNull(this.supplierId), (root, query, builder) -> builder.equal(root.get("supplier").get("id"), this.supplierId))
            .and(Objects.nonNull(this.customerId), (root, query, builder) -> builder.equal(root.get("customer").get("id"), this.customerId))
            .and(StringUtils.isNotBlank(this.supplierArticle), (root, query, builder) -> builder.like(root.get("supplierArticle"), "%" + this.supplierArticle + "%"))
            .and(StringUtils.isNotBlank(this.internalArticle), (root, q, builder) -> {
                q.distinct(true);
                var itemRoot = root.join("items");
                return builder.like(itemRoot.get("internalArticle"), "%" + this.internalArticle + "%");
            })
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .and(Objects.nonNull(this.category), (root, query, builder) -> builder.equal(root.get("category"), this.category))
            .getSpec();
    }
}
