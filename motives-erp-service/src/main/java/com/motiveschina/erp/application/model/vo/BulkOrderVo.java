package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.vo.BulkBudgetItemVo;
import com.motiveschina.erp.application.model.vo.BulkBudgetVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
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
@Schema(description = "订单简单信息")
public class BulkOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "订单编号")
    private OrderNo no;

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

    @Schema(description = "工艺书ID")
    private Long technicId;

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

    @Schema(description = "订单状态")
    private BulkOrderStatus status = BulkOrderStatus.DRAFT;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Valid
    @Schema(description = "订单明细（含成品与样品）")
    private List<BulkOrderDto.BulkOrderItemDto> items;

    @Schema(description = "报价状态")
    private CompleteStatus quotationStatus = CompleteStatus.PENDING;

    @Schema(description = "预算状态")
    private CompleteStatus budgetStatus = CompleteStatus.PENDING;

    @Schema(description = "排产状态")
    private CompleteStatus scheduleStatus = CompleteStatus.PENDING;

}

