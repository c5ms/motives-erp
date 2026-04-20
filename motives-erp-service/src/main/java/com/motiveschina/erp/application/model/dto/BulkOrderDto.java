package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.application.actions.BulkOrderAction;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "大货订单",accessMode = Schema.AccessMode.READ_ONLY)
public class BulkOrderDto {


    @Schema(description = "ID")
    private Long id;


    @Schema(description = "版本")
    private Long version;


    @Schema(description = "创建时间")
    private LocalDateTime createAt;


    @Schema(description = "更新时间")
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限")
    private BulkOrderAction action;


    @Schema(description = "订单编号")
    private OrderNo no;


    @Schema(description = "订单日期")
    private LocalDate orderDate;


    @Schema(description = "款式 ID")
    private Long styleId;


    @Schema(description = "款式信息")
    private StyleVo style;


    @Schema(description = "款描述")
    private String styleDescription;


    @Schema(description = "PO 号")
    private String po;


    @Schema(description = "PO 子单号")
    private String poItem;


    @Schema(description = "成衣单价")
    private BigDecimal unitPrice;


    @Schema(description = "大货交期日期")
    private LocalDate deliveryDate;


    @Schema(description = "交货地址")
    private String deliveryAddress;

    @Schema(description = "客户 ID")
    private Long customerId;


    @Schema(description = "客户信息")
    private CustomerVo customer;


    @Schema(description = "报价单 ID")
    private Long quotationId;


    @Schema(description = "报价单信息")
    private BulkQuotationVo quotation;


    @Schema(description = "大货规划 ID")
    private Long bomId;


    @Schema(description = "大货物料清单信息")
    private BulkBomVo bom;

    @Schema(description = "VAS物料清单ID")
    private Long vasBomId;

    @Schema(description = "VAS物料清单信息")
    private VasBomVo vasBom;


    @Schema(description = "大货预算信息")
    private BulkBudgetVo budget;


    @Schema(description = "订单预算明细")
    private BulkBudgetItemVo budgetItem;


    @Schema(description = "工艺书 ID")
    private Long technicId;


    @Schema(description = "大货工艺书信息")
    private BulkTechnicVo technic;


    @Schema(description = "币种")
    private String currency;


    @Schema(description = "尺码")
    private List<String> sizes;


    @Schema(description = "颜色")
    private String color;


    @Schema(description = "订单总件数")
    private Integer totalOrderQuantity;


    @Schema(description = "订单总金额")
    private BigDecimal totalOrderAmount;



    @Schema(description = "价格条款")
    private String incoterms;


    @Schema(description = "结汇方式")
    private String paymentMethod;


    @Schema(description = "主面料")
    private String mainFabric;


    @Schema(description = "主面料成分")
    private String mainComposition;


    @Schema(description = "接单工厂 ID")
    private Long takingFactoryId;


    @Schema(description = "接单工厂信息")
    private FactoryVo takingFactory;


    @Schema(description = "订单状态")
    private BulkOrderStatus status = BulkOrderStatus.DRAFT;


    @Schema(description = "备注")
    private String remark;


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "订单明细（含成品与样品）")
    private List<BulkOrderItemDto> items;


    @Schema(description = "报价状态")
    private CompleteStatus quotationStatus = CompleteStatus.PENDING;


    @Schema(description = "预算状态")
    private CompleteStatus budgetStatus = CompleteStatus.PENDING;


    @Schema(description = "排产完成状态")
    private CompleteStatus scheduleStatus = CompleteStatus.PENDING;


    @Schema(description = "生产完成状态")
    private CompleteStatus productionStatus = CompleteStatus.PENDING;

    @Schema(description = "发货完成状态")
    private CompleteStatus deliveryStatus = CompleteStatus.PENDING;

    @Schema(description = "已排产数量")
    private Integer scheduledQty = 0;

    @Schema(description = "未排产数量")
    private Integer unscheduledQty = 0;

    @Schema(description = "排产 ID")
    private Long productionScheduleId;

    @Schema(description = "排产汇总")
    private BulkOrderScheduleSummaryVo scheduleSummary;

    @Data
    @Schema(description = "大货订单明细")
    public static class BulkOrderItemDto {


        @Schema(description = "ID")
        private Long id;


        @Schema(description = "是否样品")
        private Boolean isSample = false;


        @Schema(description = "尺码")
        private String size;


        @Schema(description = "数量")
        private Integer originalQuantity;


        @Schema(description = "加裁数量")
        private Integer additionalQuantity;


        @Schema(description = "加裁率 (%)")
        private BigDecimal additionalRate;


        @Schema(description = "总数量")
        private Integer totalQuantity;


        @Schema(description = "已排产数量")
        private Integer scheduledQty = 0;


        @Schema(description = "未排产数量")
        private Integer unscheduledQty = 0;


        @Schema(description = "备注")
        private String remark;


        @Schema(description = "样品类型（仅样品）")
        private String sampleType;


        @Schema(description = "交付日期（仅样品）")
        private LocalDate deliveryDate;


        @Schema(description = "是否收费（仅样品）")
        private Boolean isCharge;
    }
}

