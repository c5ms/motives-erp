package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ImportOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow complete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow addMaterialImport = Allow.deny();
    private Allow editMaterialImport = Allow.deny();
    private Allow deleteMaterialImport = Allow.deny();
    private Allow addMaterialBonded = Allow.deny();
    private Allow editMaterialBonded = Allow.deny();
    private Allow deleteMaterialBonded = Allow.deny();
    private Allow adjustEntryAmount = Allow.deny();
}