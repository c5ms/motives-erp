package com.motiveschina.erp.domain.common.log;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

@Getter
@Builder
public class OperationHistoryFilter implements DomainFilter<OperationHistory> {
    private String bizType;
    private Long bizId;

    @Override
    public Specification<OperationHistory> toSpec() {
        return Specifications.query(OperationHistory.class)
            .and(Objects.nonNull(this.bizType), (root, query, builder) -> builder.equal(root.get("bizData").get("type"), this.bizType))
            .and(Objects.nonNull(this.bizId), (root, query, builder) -> builder.equal(root.get("bizData").get("id"), this.bizId))
            .getSpec();
    }
}
