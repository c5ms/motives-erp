package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "进口单查询条件")
public class MaterialImportOrderQuery {

    @Schema(description = "进口单号（模糊）")
    private String no;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "状态")
    private MaterialImportOrderStatus status;

    @Schema(description = "创建日期起")
    private LocalDate createDateFrom;

    @Schema(description = "创建日期止")
    private LocalDate createDateTo;
}
