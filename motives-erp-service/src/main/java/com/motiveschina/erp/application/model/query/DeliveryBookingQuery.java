package com.motiveschina.erp.application.model.query;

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
@Schema(description = "订舱查询")
public class DeliveryBookingQuery {

    @Schema(description = "订舱编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "创建开始日期")
    private LocalDate createAtStart;

    @Schema(description = "创建结束日期")
    private LocalDate createAtEnd;
}
