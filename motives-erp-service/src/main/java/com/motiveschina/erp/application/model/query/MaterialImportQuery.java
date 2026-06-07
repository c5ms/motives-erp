package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料进口一览查询条件")
public class MaterialImportQuery {

    @Schema(description = "进口单号（模糊）")
    private String importOrderNo;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "公司主体ID")
    private Long companyId;

    @Schema(description = "收货工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "进口单状态")
    private MaterialImportOrderStatus materialImportOrderStatus;

    @Schema(description = "货物类型")
    private GoodType goodType;
}
