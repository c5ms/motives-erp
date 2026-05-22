package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "出货单简要信息")
public class ShipmentOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单编号")
    private String no;

    @Schema(description = "进舱编号")
    private String loadingNo;

    @Schema(description = "客户简称")
    private String customerShortName;
}
