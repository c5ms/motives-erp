package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "大货订单保存命令")
public class BulkOrderSaveCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "订单日期不能为空")
    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @NotNull(message = "款式 ID 不能为空")
    @Schema(description = "款式 ID")
    private Long styleId;

    @Size(max = 500, message = "款描述长度不能超过 500 个字符")
    @Schema(description = "款描述")
    private String styleDescription;

    @NotBlank(message = "PO 号不能为空")
    @Size(max = 50, message = "PO 号长度不能超过 50 个字符")
    @Schema(description = "PO 号")
    private String po;

    @Size(max = 50, message = "PO 子单号长度不能超过 50 个字符")
    @Schema(description = "PO 子单号")
    private String poItem;

    @NotNull(message = "成衣单价不能为空")
    @Schema(description = "成衣单价")
    private BigDecimal unitPrice;

    @Schema(description = "大货交期日期")
    private LocalDate deliveryDate;

    @Schema(description = "客户要求出厂日")
    private LocalDate customerRequestedFactoryDate;

    @Schema(description = "客户要求离港日")
    private LocalDate customerRequestedDepartureDate;

    @Schema(description = "客户要求到港日")
    private LocalDate customerRequestedArrivalDate;

    @Size(max = 500, message = "交货地址长度不能超过 500 个字符")
    @Schema(description = "交货地址")
    private String deliveryAddress;

    @NotNull(message = "客户 ID 不能为空")
    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "报价单 ID，保存时传入用于绑定报价")
    private Long quotationId;

    @NotBlank(message = "币种不能为空")
    @Size(max = 20, message = "币种长度不能超过 20 个字符")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "尺码")
    private List<String> sizes;

    @Size(max = 100, message = "成衣颜色长度不能超过 100 个字符")
    @Schema(description = "颜色")
    private String color;

    @Size(max = 50, message = "价格条款长度不能超过 50 个字符")
    @Schema(description = "价格条款")
    private String incoterms;

    @Size(max = 50, message = "结汇方式长度不能超过 50 个字符")
    @Schema(description = "结汇方式")
    private String paymentMethod;

    @Size(max = 200, message = "主面料长度不能超过 200 个字符")
    @Schema(description = "主面料")
    private String mainFabric;

    @Size(max = 200, message = "主面料成分长度不能超过 200 个字符")
    @Schema(description = "主面料成分")
    private String mainComposition;

    @Schema(description = "接单工厂 ID")
    private Long takingFactoryId;

    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    @Schema(description = "备注")
    private String remark;
}
