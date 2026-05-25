package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 采购单权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class PurchaseOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow review = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow invalidate = Allow.deny();
    private Allow regenerateContract = Allow.deny();

}
