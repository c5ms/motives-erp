package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购岗位简单信息")
public class PurchasePositionVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "岗位名称")
    private String name;
}
