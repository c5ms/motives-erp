// Action 模板：用于后台控制前端按钮/交互入口（$action）
// 参考：BulkOrderAction.java
package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class XxxAction implements Action {

    // 约定：默认 deny，Checker 再按状态/用户快速放行
    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();

}

