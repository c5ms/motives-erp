package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ExportOrderAction implements Action {

    private Allow delete = Allow.deny();

    private Allow complete = Allow.deny();

    private Allow editWarehouseFields = Allow.deny();

    private Allow revoke = Allow.deny();
}
