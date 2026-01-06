package com.motiveschina.erp.domain.approval;

import com.motiveschina.erp.framework.core.DomainFilter;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

@Getter
@Builder
public final class DingApprovalFilter implements DomainFilter<DingApproval> {

    private String processInstanceId;
    private String title;
    private String status;
    private String originatorUserId;

    @Override
    public Specification<DingApproval> toSpec() {
        return Specifications.query(DingApproval.class)
            .and(StringUtils.isNotBlank(processInstanceId), (root, query, builder) -> builder.like(root.get(DingApproval.Fields.processInstanceId), "%" + processInstanceId + "%"))
            .and(StringUtils.isNotBlank(title), (root, query, builder) -> builder.like(root.get(DingApproval.Fields.title), "%" + title + "%"))
            .and(StringUtils.isNotBlank(status), (root, query, builder) -> builder.equal(root.get(DingApproval.Fields.status), status))
            .and(StringUtils.isNotBlank(originatorUserId), (root, query, builder) -> builder.equal(root.get(DingApproval.Fields.originatorUserId), originatorUserId))
            .getSpec();
    }
}

