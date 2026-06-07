package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "进口单简要信息")
public class MaterialImportOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "进口单号")
    private String no;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private MaterialImportOrderStatus status;
}
