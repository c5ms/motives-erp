package com.motiveschina.erp.develop.dto;

import com.motiveschina.erp.domain.order.SalesOrderType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建测试订单")
public class CreateTestSalesOrderDto {

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID", required = true)
    private Long customerId;

    @NotNull(message = "订单日期不能为空")
    @Schema(description = "订单日期", required = true)
    private LocalDate orderDate;

    @NotBlank(message = "款号不能为空")
    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号", required = true)
    private String styleNo;

    @Size(max = 500, message = "款描述长度不能超过500个字符")
    @Schema(description = "款描述")
    private String styleDescription;

    @NotNull(message = "订单类型不能为空")
    @Schema(description = "订单类型", required = true)
    private SalesOrderType orderType;

    @NotBlank(message = "客户单号不能为空")
    @Size(max = 50, message = "客户单号长度不能超过50个字符")
    @Schema(description = "客户单号", required = true)
    private String customerOrderNo;

    @Size(max = 50, message = "客户子单号长度不能超过50个字符")
    @Schema(description = "客户子单号")
    private String customerOrderItemNo;

    @Valid
    @Schema(description = "成衣单件预算项构成")
    private CreateTestSalesOrderBudgetDto budget;

    @NotNull(message = "成衣单价不能为空")
    @Schema(description = "成衣单价", required = true)
    private BigDecimal unitPrice;

    @NotNull(message = "大货交期日期不能为空")
    @Schema(description = "大货交期日期", required = true)
    private LocalDate deliveryDate;

    @Size(max = 500, message = "交货地址长度不能超过500个字符")
    @Schema(description = "交货地址")
    private String deliveryAddress;

    @Size(max = 500, message = "订单样图长度不能超过500个字符")
    @Schema(description = "订单样图")
    private String image;

    @Size(max = 50, message = "品名长度不能超过50个字符")
    @Schema(description = "品名")
    private String productName;

    @NotBlank(message = "币种不能为空")
    @Size(max = 20, message = "币种长度不能超过20个字符")
    @Schema(description = "币种", required = true)
    private String currency;

    @Size(max = 20, message = "单位长度不能超过20个字符")
    @Schema(description = "单位")
    private String unit;

    @Schema(description = "尺码")
    private List<String> sizes;

    @Schema(description = "颜色")
    private List<String> colors;

    @Size(max = 50, message = "季节长度不能超过50个字符")
    @Schema(description = "季节")
    private String season;

    @Size(max = 50, message = "价格条款长度不能超过50个字符")
    @Schema(description = "价格条款")
    private String incoterms;

    @Size(max = 50, message = "结汇方式长度不能超过50个字符")
    @Schema(description = "结汇方式")
    private String paymentMethod;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Valid
    @Schema(description = "订单色码数量明细")
    private List<CreateTestSalesOrderItemDto> items;

    @Schema(description = "报价单ID")
    private Long quotationId;

    @Schema(description = "报价单明细ID")
    private Long quotationItemId;
}
