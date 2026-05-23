package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.ShipmentProgress;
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

    @Schema(description = "出运进度")
    private ShipmentProgress shipmentProgress;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "包装描述")
    private String packingDescription;
}
