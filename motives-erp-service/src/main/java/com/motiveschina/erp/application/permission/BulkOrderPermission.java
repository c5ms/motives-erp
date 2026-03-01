package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.framework.core.permission.Permission;
import com.motiveschina.erp.framework.core.permission.Permit;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 大货订单权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class BulkOrderPermission implements Permission {

    private Permit edit = Permit.deny();
    private Permit submit = Permit.deny();
    private Permit delete = Permit.deny();

}
