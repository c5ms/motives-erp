package com.motiveschina.erp.domain.common.style;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public final class StyleFilter implements DomainFilter<Style> {

    private Long customerId;
    private String styleNo;
    private String styleName;
    private String season;
    private StyleStatus status;

    @Override
    public Specification<Style> toSpec() {
        return Specifications.query(Style.class)
            .and(Objects.nonNull(customerId), (root, query, builder) -> builder.equal(root.get("customer").get("id"), customerId))
            .and(StringUtils.isNotBlank(styleNo), (root, query, builder) -> builder.like(root.get("styleNo"), "%" + styleNo + "%"))
            .and(StringUtils.isNotBlank(styleName), (root, query, builder) -> builder.like(root.get("styleName"), "%" + styleName + "%"))
            .and(StringUtils.isNotBlank(season), (root, query, builder) -> builder.like(root.get("season"), "%" + season + "%"))
            .and(Objects.nonNull(status), (root, query, builder) -> builder.equal(root.get("status"), status))
            .getSpec();
    }
}
