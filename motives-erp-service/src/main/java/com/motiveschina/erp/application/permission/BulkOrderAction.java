package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.framework.core.permission.Action;
import com.motiveschina.erp.framework.core.permission.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 大货订单权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class BulkOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();

}
