package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkBudgetVo;
import com.motiveschina.erp.application.model.vo.BulkBomVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.QuotationItemVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.TechnicManualVo;
import com.motiveschina.erp.domain.shared.model.IsCompleted;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.shared.no.No;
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
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货订单")
public class BulkOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "订单编号")
    private No no;

    @NotNull(message = "订单日期不能为空")
    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @NotBlank(message = "款号不能为空")
    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号")
    private String styleNo;

    @Size(max = 500, message = "款描述长度不能超过500个字符")
    @Schema(description = "款描述")
    private String styleDescription;

    @NotBlank(message = "客户单号不能为空")
    @Size(max = 50, message = "客户单号长度不能超过50个字符")
    @Schema(description = "客户单号")
    private String customerOrderNo;

    @Size(max = 50, message = "客户子单号长度不能超过50个字符")
    @Schema(description = "客户子单号")
    private String customerOrderItemNo;

    @Schema(description = "报价成本")
    private BigDecimal quotationCost;

    @Schema(description = "报价单价")
    private BigDecimal quotationPrice;

    @Schema(description = "报价GP")
    private BigDecimal quotationGp;

    @Schema(description = "预算成本")
    private BigDecimal budgetCost;

    @Schema(description = "预算毛利率")
    private BigDecimal budgetGp;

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

    @Schema(description = "报价单ID")
    private Long quotationId;

    @Schema(description = "报价单明细ID")
    private Long quotationItemId;

    @Schema(description = "报价项信息", accessMode = Schema.AccessMode.READ_ONLY)
    private QuotationItemVo quotation;

    @Schema(description = "大货规划ID")
    private Long bomId;

    @Schema(description = "大货物料清单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBomVo bom;

    @Schema(description = "大货预算ID")
    private Long budgetId;

    @Schema(description = "大货预算信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkBudgetVo budget;

    @Schema(description = "工艺书ID")
    private Long technicId;

    @Schema(description = "工艺书信息", accessMode = Schema.AccessMode.READ_ONLY)
    private TechnicManualVo technic;

    @Size(max = 50, message = "品名长度不能超过50个字符")
    @Schema(description = "品名")
    private String productName;

    @NotBlank(message = "款号不能为空")
    @Size(max = 20, message = "币种长度不能超过20个字符")
    @Schema(description = "币种")
    private String currency;

    @Size(max = 20, message = "单位长度不能超过20个字符")
    @Schema(description = "单位")
    private String unit;

    @Schema(description = "尺码")
    private List<String> sizes;

    @Size(max = 100, message = "成衣颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "大货件数总数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalQuantity;

    @Size(max = 50, message = "季节长度不能超过50个字符")
    @Schema(description = "季节")
    private String season;

    @Size(max = 50, message = "价格条款长度不能超过50个字符")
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

    @Schema(description = "对外工厂ID")
    private Long factoryId;

    @Schema(description = "对外工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "订单状态")
    @Builder.Default
    private BulkOrderStatus status = BulkOrderStatus.DRAFT;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Valid
    @Schema(description = "订单色码数量明细")
    private List<BulkOrderItemDto> items;

    @Valid
    @Schema(description = "订单样品明细")
    private List<BulkOrderSampleDto> samples;

    @Schema(description = "报价状态")
    @Builder.Default
    private IsCompleted quotationStatus = IsCompleted.PENDING;

    @Schema(description = "预算状态")
    @Builder.Default
    private IsCompleted budgetStatus = IsCompleted.PENDING;

    @Schema(description = "排产状态")
    @Builder.Default
    private IsCompleted scheduleStatus = IsCompleted.PENDING;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

