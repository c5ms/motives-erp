package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.customs.declaration.CustomsDeclarationStatus;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "报关受理查询")
public class CustomsDeclarationQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "货物类型")
    private DeliveryGoodType goodType;

    @Schema(description = "报关模式")
    private DeliveryTradeMode tradeMode;

    @Schema(description = "状态")
    private CustomsDeclarationStatus status;

    @Schema(description = "起运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;
}