package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.framework.core.permission.Action;
import com.motiveschina.erp.framework.core.permission.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 采购合同权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class MaterialPurchaseContractAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow review = Allow.deny();
    private Allow revoke = Allow.deny();

    // 收料
    private Allow receive = Allow.deny();

    private Allow regenerateContract = Allow.deny();

}
