// ActionChecker 模板：只做“状态 + 当前用户”快判断（无复杂查询/权限系统/跨上下文）
// 设计思想：打开本类即可理解该聚合在何种状态下允许哪些 GUI 操作；属应用层入口编排，非业务校验
// 参考：BulkOrderActionChecker.java
package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class XxxActionChecker extends AbstractActionChecker<XxxAggregate, XxxAction> {

    @Override
    protected XxxAction doAuthorize(XxxAggregate agg) {
        // 1) 只依赖数据本身状态（必要字段）+ 当前用户信息
        // var currentUser = ServiceUtils.getCurrentUser();

        boolean isDraft = agg.getStatus() == XxxStatus.DRAFT;
        boolean isEffective = agg.getStatus() == XxxStatus.EFFECTIVE;
        boolean isRevoked = agg.getStatus() == XxxStatus.REVOKED;

        var action = new XxxAction();

        // 2) 允许/拒绝可附带原因，用于前端提示（可选）
        action.setEdit(Allow.allow());
        action.setSubmit(Allow.allowWhen(isDraft || isRevoked, "只有草稿或已撤销可提交"));
        action.setDelete(Allow.allowWhen(isDraft || isRevoked, "只有草稿或已撤销可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有生效状态可撤销"));

        // 3) 不在 ActionChecker 做复杂校验：需要其它上下文的约束，放到写接口里兜底校验
        // 例如：提交时 sku 不能为空、撤销时不能已排产/已采购等

        return action;
    }
}

