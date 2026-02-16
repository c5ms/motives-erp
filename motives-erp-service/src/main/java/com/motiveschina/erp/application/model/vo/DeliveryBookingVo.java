package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订舱简要信息")
public class DeliveryBookingVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订舱编号")
    private OrderNo no;

    @Schema(description = "状态")
    private DeliveryBookingStatus status;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "订舱日期")
    private LocalDate bookedAt;
}
