package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.order.SalesOrderStatus;
import com.motiveschina.erp.domain.order.SalesOrderType;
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
@Schema(description = "销售订单")
public class SalesOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "订单编号")
    private OrderNo orderNo;

    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "订单类型")
    private SalesOrderType orderType;

    @Schema(description = "客户单号")
    private String customerOrderNo;

    @Schema(description = "客户子单号")
    private String customerOrderItemNo;

    @Schema(description = "成衣单价")
    private BigDecimal unitPrice;

    @Schema(description = "大货交期日期")
    private LocalDate deliveryDate;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "品名")
    private String productName;

    @Schema(description = "订单状态")
    private SalesOrderStatus status;

    @Schema(description = "执行计划ID")
    private Long executionId;
}

