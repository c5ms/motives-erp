package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.application.actions.BulkOrderAction;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "大货订单")
public class BulkOrderDto {

    @Schema(description = "ID")
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY,value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderAction action;

    @Schema(description = "订单编号")
    private OrderNo no;

    @NotNull(message = "订单日期不能为空")
    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @NotNull(message = "款式 ID 不能为空")
    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Size(max = 500, message = "款描述长度不能超过 500 个字符")
    @Schema(description = "款描述")
    private String styleDescription;

    @NotBlank(message = "PO号不能为空")
    @Size(max = 50, message = "PO号长度不能超过50个字符")
    @Schema(description = "PO号")
    private String po;

    @Size(max = 50, message = "PO子单号长度不能超过50个字符")
    @Schema(description = "PO子单号")
    private String poItem;

    @NotNull(message = "成衣单价不能为空")
    @Schema(description = "成衣单价")
    private BigDecimal unitPrice;

    @Schema(description = "大货交期日期")
    private LocalDate deliveryDate;

    @Size(max = 500, message = "交货地址长度不能超过500个字符")
    @Schema(description = "交货地址")
    private String deliveryAddress;

    @Size(max = 500, message = "订单样图长度不能超过500个字符")
    @Schema(description = "订单样图")
    private String image;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "报价单ID，保存时传入用于绑定报价")
    private Long quotationId;

    @Schema(description = "报价单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkQuotationVo quotation;

    @Schema(description = "大货规划ID")
    private Long bomId;

    @Schema(description = "大货物料清单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBomVo bom;

    @Schema(description = "大货预算信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBudgetVo budget;

    @Schema(description = "订单预算明细", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBudgetItemVo budgetItem;

    @Schema(description = "工艺书ID")
    private Long technicId;

    @Schema(description = "大货工艺书信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkTechnicVo technic;

    @NotBlank(message = "币种不能为空")
    @Size(max = 20, message = "币种长度不能超过20个字符")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "尺码")
    private List<String> sizes;

    @Size(max = 100, message = "成衣颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "订单总件数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalOrderQuantity;

    @Schema(description = "订单总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalOrderAmount;

    @Schema(description = "排产预计金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal scheduledAmount;

    @Size(max = 50, message = "价格条款长度不能超过 50 个字符")
    @Schema(description = "价格条款")
    private String incoterms;

    @Size(max = 50, message = "结汇方式长度不能超过50个字符")
    @Schema(description = "结汇方式")
    private String paymentMethod;

    @Size(max = 200, message = "主面料长度不能超过200个字符")
    @Schema(description = "主面料")
    private String mainFabric;

    @Size(max = 200, message = "主面料成分长度不能超过200个字符")
    @Schema(description = "主面料成分")
    private String mainComposition;

    @Schema(description = "接单工厂ID")
    private Long takingFactoryId;

    @Schema(description = "接单工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo takingFactory;

    @Schema(description = "订单状态")
    private BulkOrderStatus status = BulkOrderStatus.DRAFT;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Valid
    @Schema(description = "订单明细（含成品与样品）")
    private List<BulkOrderItemDto> items;

    @Schema(description = "报价状态")
    private CompleteStatus quotationStatus = CompleteStatus.PENDING;

    @Schema(description = "预算状态")
    private CompleteStatus budgetStatus = CompleteStatus.PENDING;

    @Schema(description = "排产完成状态")
    private CompleteStatus scheduleStatus = CompleteStatus.PENDING;

    @Schema(description = "已排产数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer scheduledQuantity = 0;

    @Schema(description = "已生产数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer producedQuantity = 0;

    @Schema(description = "生产完成状态", accessMode = Schema.AccessMode.READ_ONLY)
    private CompleteStatus productionStatus = CompleteStatus.PENDING;

    @Data
    @Schema(description = "大货订单明细")
    public static class BulkOrderItemDto {

        @Schema(description = "ID")
        private Long id;

        @Schema(description = "是否样品")
        private Boolean isSample = false;

        @NotBlank(message = "尺码不能为空")
        @Size(max = 50, message = "尺码长度不能超过50个字符")
        @Schema(description = "尺码")
        private String size;

        @NotNull(message = "数量不能为空")
        @Schema(description = "数量")
        private Integer originalQuantity;

        @Schema(description = "加裁数量")
        private Integer additionalQuantity;

        @Schema(description = "加裁率(%)")
        private BigDecimal additionalRate;

        @Schema(description = "总数量")
        private Integer totalQuantity;

        @Size(max = 100, message = "备注长度不能超过100个字符")
        @Schema(description = "备注")
        private String remark;

        @Size(max = 50, message = "样品类型长度不能超过50个字符")
        @Schema(description = "样品类型（仅样品）")
        private String sampleType;

        @Schema(description = "交付日期（仅样品）")
        private LocalDate deliveryDate;

        @Schema(description = "是否收费（仅样品）")
        private Boolean isCharge;
    }
}

