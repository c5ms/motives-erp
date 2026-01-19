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
    private String processCode;
    private String businessId;
    private String contractNo;
    private String allExecutedUserIds;
    private String waitExecutorUserIds;
    private String executedUserIds;
    private String ccUserId;

    @Override
    public Specification<DingApproval> toSpec() {
        return Specifications.query(DingApproval.class)
            .and(StringUtils.isNotBlank(processInstanceId), (root, query, builder) -> builder.like(root.get(DingApproval.Fields.processInstanceId), "%" + processInstanceId + "%"))
            .and(StringUtils.isNotBlank(title), (root, query, builder) -> builder.like(root.get(DingApproval.Fields.title), "%" + title + "%"))
            .and(StringUtils.isNotBlank(status), (root, query, builder) -> {
                try {
                    DingApprovalStatus statusEnum = DingApprovalStatus.valueOf(status);
                    return builder.equal(root.get(DingApproval.Fields.status), statusEnum);
                } catch (IllegalArgumentException e) {
                    return builder.disjunction();
                }
            })
            .and(StringUtils.isNotBlank(originatorUserId), (root, query, builder) -> builder.equal(root.get(DingApproval.Fields.originatorUserId), originatorUserId))
            .and(StringUtils.isNotBlank(processCode), (root, query, builder) -> builder.equal(root.get(DingApproval.Fields.processCode), processCode))
            .and(StringUtils.isNotBlank(businessId), (root, query, builder) -> builder.like(root.get(DingApproval.Fields.businessId), "%" + businessId + "%"))
            .and(StringUtils.isNotBlank(contractNo), (root, query, builder) -> {
                var basicInfoPath = root.get(DingApproval.Fields.basicInfo).as(String.class);
                var extractedContractNo = builder.function("JSON_EXTRACT", String.class,
                    basicInfoPath,
                    builder.literal("$.contractNo")
                );
                return builder.like(extractedContractNo.as(String.class), "%" + contractNo + "%");
            })
            .and(StringUtils.isNotBlank(allExecutedUserIds), (root, query, builder) -> {
                var allExecutedUserIdsPath = root.get(DingApproval.Fields.allExecutedUserIds).as(String.class);
                return builder.isTrue(
                    builder.function("JSON_CONTAINS", Boolean.class,
                        allExecutedUserIdsPath,
                        builder.literal("\"" + allExecutedUserIds + "\"")
                    )
                );
            })
            .and(StringUtils.isNotBlank(waitExecutorUserIds), (root, query, builder) -> {
                var waitExecutorUserIdsPath = root.get(DingApproval.Fields.waitExecutorUserIds).as(String.class);
                return builder.isTrue(
                    builder.function("JSON_CONTAINS", Boolean.class,
                        waitExecutorUserIdsPath,
                        builder.literal("\"" + waitExecutorUserIds + "\"")
                    )
                );
            })
            .and(StringUtils.isNotBlank(executedUserIds), (root, query, builder) -> {
                var executedUserIdsPath = root.get(DingApproval.Fields.executedUserIds).as(String.class);
                return builder.isTrue(
                    builder.function("JSON_CONTAINS", Boolean.class,
                        executedUserIdsPath,
                        builder.literal("\"" + executedUserIds + "\"")
                    )
                );
            })
            .and(StringUtils.isNotBlank(ccUserId), (root, query, builder) -> {
                var ccUserIdsPath = root.get(DingApproval.Fields.ccUserIds).as(String.class);
                return builder.isTrue(
                    builder.function("JSON_CONTAINS", Boolean.class,
                        ccUserIdsPath,
                        builder.literal("\"" + ccUserId + "\"")
                    )
                );
            })
            .getSpec();
    }
}

