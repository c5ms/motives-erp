package com.motiveschina.erp.application.model.command;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AddMaterialImportCommand {
    List<MaterialImportItem> items;

    @Data
    public static class MaterialImportItem {
        Long purchaseScheduleId;
        BigDecimal importQty;
        String purchaseCurrency;
        BigDecimal contractUnitPrice;
    }
}