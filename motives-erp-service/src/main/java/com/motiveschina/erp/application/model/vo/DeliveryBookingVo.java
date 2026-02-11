package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订舱简要信息")
public class DeliveryBookingVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订舱编号")
    private No no;

    @Schema(description = "状态")
    private String status;
}
