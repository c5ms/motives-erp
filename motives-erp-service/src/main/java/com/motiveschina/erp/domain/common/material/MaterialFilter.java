package com.motiveschina.erp.domain.common.material;

import com.motiveschina.erp.domain.dictionary.BizDictStatus;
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

    private MaterialCategory category;
    private String subcategory;
    private String name;
    private BizDictStatus status;

    @Override
    public Specification<Material> toSpec() {
        return Specifications.query(Material.class)
            .and(Objects.nonNull(category), (root, query, builder) -> builder.equal(root.get("category"), category))
            .and(StringUtils.isNotBlank(subcategory), (root, query, builder) -> builder.like(root.get("subcategory"), "%" + subcategory + "%"))
            .and(StringUtils.isNotBlank(name), (root, query, builder) -> builder.like(root.get("name"), "%" + name + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}

