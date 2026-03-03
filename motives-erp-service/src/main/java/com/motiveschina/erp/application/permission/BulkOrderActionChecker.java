package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.framework.core.permission.AbstractActionChecker;
import com.motiveschina.erp.framework.core.permission.Allow;
import org.springframework.stereotype.Component;


@Component
public class BulkOrderActionChecker extends AbstractActionChecker<BulkOrder, BulkOrderAction> {

    @Override
    protected BulkOrderAction doAuthorize(BulkOrder order) {
        boolean isDraft = order.getStatus() == BulkOrderStatus.DRAFT;
        var permission = new BulkOrderAction();
        permission.setEdit(Allow.allow());
        permission.setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"));
        permission.setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"));
        return permission;
    }
}
