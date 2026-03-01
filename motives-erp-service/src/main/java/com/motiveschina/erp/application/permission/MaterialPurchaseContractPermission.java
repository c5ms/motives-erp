package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.framework.core.permission.Permission;
import com.motiveschina.erp.framework.core.permission.Permit;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 采购合同权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class MaterialPurchaseContractPermission implements Permission {

    private Permit edit = Permit.deny();
    private Permit submit = Permit.deny();
    private Permit delete = Permit.deny();
    private Permit review = Permit.deny();
    private Permit revoke = Permit.deny();

    // 收料
    private Permit receive = Permit.deny();

    private Permit regenerateContract = Permit.deny();

}
