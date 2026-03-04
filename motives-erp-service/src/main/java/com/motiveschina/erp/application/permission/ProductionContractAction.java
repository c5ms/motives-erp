package com.motiveschina.erp.application.permission;

import com.motiveschina.erp.framework.core.permission.Action;
import com.motiveschina.erp.framework.core.permission.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ProductionContractAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow regenerateContract = Allow.deny();
}
