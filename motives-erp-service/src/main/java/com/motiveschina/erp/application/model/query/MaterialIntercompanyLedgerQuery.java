package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "跨公司物料台账查询条件")
public class MaterialIntercompanyLedgerQuery {

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "卖方公司ID")
    private Long sellerId;

    @Schema(description = "买方公司ID")
    private Long buyerId;
}