package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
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
@Schema(description = "订单简单信息")
public class BulkOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "订单编号")
    private OrderNo no;

    @Schema(description = "成衣单价")
    private BigDecimal unitPrice;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "客户订单号")
    private String customerOrderNo;

    @Schema(description = "客户子单号")
    private String customerOrderItemNo;

    @Schema(description = "款号")
    private String styleNo;

    @Size(max = 100, message = "成衣颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "款号描述")
    private String styleDescription;

    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @Schema(description = "交期日期")
    private LocalDate deliveryDate;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "成衣单位")
    private String unit;
}

