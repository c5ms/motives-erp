package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "创建订舱")
public class DeliveryBookingCreateCommand {

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long customerId;

    @Schema(description = "货物类型")
    private DeliveryGoodType goodType;

    @Schema(description = "报关模式")
    private DeliveryTradeMode tradeMode;

    @Schema(description = "买方公司ID（物料出口必填）")
    private Long buyerId;

    @Schema(description = "卖方公司ID")
    private Long sellerId;
}
