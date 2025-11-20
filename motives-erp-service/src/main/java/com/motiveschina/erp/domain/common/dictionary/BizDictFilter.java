package com.motiveschina.erp.domain.common.dictionary;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class BizDictFilter implements DomainFilter<BizDict> {

    private String dictionary;
    private String code;
    private String label;
    private BizDictStatus status;

    public Specification<BizDict> toSpec() {
        return Specifications.query(BizDict.class)
            .and(StringUtils.isNotBlank(this.dictionary), (root, query, builder) -> builder.like(root.get("dictionary"), "%" + this.dictionary + "%"))
            .and(StringUtils.isNotBlank(this.code), (root, query, builder) -> builder.like(root.get("code"), "%" + this.code + "%"))
            .and(StringUtils.isNotBlank(this.label), (root, query, builder) -> builder.like(root.get("label"), "%" + this.label + "%"))
            .and(Objects.nonNull(this.status), (root, query, builder) -> builder.equal(root.get("status"), this.status))
            .getSpec();
    }
}

