package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出运委托简要信息")
public class DeliveryRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "委托编号")
    private OrderNo no;

    @Schema(description = "船期")
    private LocalDate shipDate;

    @Schema(description = "状态")
    private DeliveryRequestStatus status;
}
