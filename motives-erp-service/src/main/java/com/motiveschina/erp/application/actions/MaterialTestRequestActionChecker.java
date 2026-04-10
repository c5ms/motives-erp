package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.material.testing.MaterialTestRequest;
import com.motiveschina.erp.domain.material.testing.MaterialTestRequestStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class MaterialTestRequestActionChecker extends AbstractActionChecker<MaterialTestRequest, MaterialTestRequestAction> {

    @Override
    protected MaterialTestRequestAction doAuthorize(MaterialTestRequest request) {
        MaterialTestRequestStatus status = request.getStatus();

        boolean isDraft = status == MaterialTestRequestStatus.DRAFT;
        boolean isEffective = status == MaterialTestRequestStatus.EFFECTIVE;
        boolean isOngoing = status == MaterialTestRequestStatus.ONGOING;
        boolean isCompleted = status == MaterialTestRequestStatus.COMPLETED;
        boolean isRevoked = status == MaterialTestRequestStatus.REVOKED;

        boolean canEditOrDelete = isDraft || isRevoked;
        boolean canRevoke = isDraft || isEffective || isOngoing;
        boolean canSettle = isCompleted && !Boolean.TRUE.equals(request.getIsSettled());

        return new MaterialTestRequestAction()
            .setEdit(Allow.allowWhen(canEditOrDelete, "只有草稿或撤销状态可编辑"))
            .setDelete(Allow.allowWhen(canEditOrDelete, "只有草稿或撤销状态可删除"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setStart(Allow.allowWhen(isEffective, "只有已生效状态可开始测试"))
            .setComplete(Allow.allowWhen(isOngoing, "只有执行中状态可完成测试"))
            .setSettle(Allow.allowWhen(canSettle, "只有已完成且未结算状态可结算"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有草稿、已生效或执行中状态可撤销"));
    }
}