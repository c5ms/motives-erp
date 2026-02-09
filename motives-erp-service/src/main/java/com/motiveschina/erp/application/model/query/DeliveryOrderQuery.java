package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "货运单查询条件")
public class DeliveryOrderQuery {

    @Schema(description = "货运单编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "目的港")
    private String destinationPort;

    @Schema(description = "创建时间开始")
    private LocalDate createAtStart;

    @Schema(description = "创建时间结束")
    private LocalDate createAtEnd;
}
