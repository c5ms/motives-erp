package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建订舱")
public class DeliveryBookingCreateCommand {

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long customerId;

    @Schema(description = "货物类型")
    private DeliveryGoodType goodType;
}
