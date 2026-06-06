package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.core.model.BudgetProgress;
import com.motiveschina.erp.domain.core.model.QuotationProgress;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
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

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息")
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

    @Schema(description = "客户要求出厂日")
    private LocalDate customerRequestedFactoryDate;

    @Schema(description = "客户要求离港日")
    private LocalDate customerRequestedDepartureDate;

    @Schema(description = "客户要求到港日")
    private LocalDate customerRequestedArrivalDate;

    @Size(max = 500, message = "交货地址长度不能超过 500 个字符")
    @Schema(description = "交货地址")
    private String deliveryAddress;

    @Schema(description = "工艺书ID")
    private Long technicId;

    @NotBlank(message = "款号不能为空")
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

    @Schema(description = "接单工厂ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long takingFactoryId;

    @Schema(description = "生产工厂ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long productionFactoryId;

    @Schema(description = "订单状态")
    private BulkOrderStatus status;

    @Schema(description = "是否已走货")
    private Boolean isDelivered;

    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报价进度")
    private QuotationProgress quotationProgress;

    @Schema(description = "预算进度")
    private BudgetProgress budgetProgress;

    @Schema(description = "排产 ID")
    private Long productionScheduleId;

    @Schema(description = "订单明细")
    private List<BulkOrderItemDto> items;

}
