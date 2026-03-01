package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.framework.core.permission.AbstractPermissionAuthorizer;
import com.motiveschina.erp.framework.core.permission.Permit;
import org.springframework.stereotype.Component;


@Component
public class BulkOrderAuthorizer extends AbstractPermissionAuthorizer<BulkOrder, BulkOrderPermission> {

    @Override
    protected BulkOrderPermission doAuthorize(BulkOrder order) {
        boolean isDraft = order.getStatus() == BulkOrderStatus.DRAFT;
        var permission = new BulkOrderPermission();
        permission.setEdit(Permit.allowWhen(isDraft, "只有草稿状态可编辑"));
        permission.setSubmit(Permit.allowWhen(isDraft, "只有草稿状态可提交"));
        permission.setDelete(Permit.allowWhen(isDraft, "只有草稿状态可删除"));
        return permission;
    }
}
