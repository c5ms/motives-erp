package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "出运订舱单保存命令")
public class ShipmentBookingCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Size(max = 200, message = "品名中文长度不能超过200个字符")
    @Schema(description = "品名中文")
    private String productName;

    @Size(max = 200, message = "品名外文长度不能超过200个字符")
    @Schema(description = "品名外文")
    private String productNameEn;

    @Schema(description = "发票号列表")
    private List<String> invoiceNos;

    @Size(max = 100, message = "装运港长度不能超过100个字符")
    @Schema(description = "装运港")
    private String portOfLoading;

    @Size(max = 100, message = "目的港长度不能超过100个字符")
    @Schema(description = "目的港")
    private String portOfDestination;

    @Size(max = 100, message = "收货人长度不能超过100个字符")
    @Schema(description = "收货人")
    private String consignee;

    @Size(max = 100, message = "收货人外文长度不能超过100个字符")
    @Schema(description = "收货人外文")
    private String consigneeEn;

    @Size(max = 200, message = "收货人地址长度不能超过200个字符")
    @Schema(description = "收货人地址")
    private String consigneeAddress;

    @Size(max = 100, message = "通知人长度不能超过100个字符")
    @Schema(description = "通知人")
    private String notifier;

    @Size(max = 100, message = "装运联系人长度不能超过100个字符")
    @Schema(description = "装运联系人")
    private String loadingContact;

    @Schema(description = "到仓日期")
    private LocalDate warehouseDate;

    @Schema(description = "交货日期")
    private LocalDate deliveryDate;

    @Size(max = 50, message = "箱型长度不能超过50个字符")
    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Size(max = 50, message = "运输方式长度不能超过50个字符")
    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "预计总件数")
    private Integer totalEstimatedQty;

    @Schema(description = "预计总重量")
    private BigDecimal totalEstimatedWeight;

    @Schema(description = "预计总体积")
    private BigDecimal totalEstimatedVolume;

    @Schema(description = "实际总件数")
    private Integer totalActualQty;

    @Schema(description = "实际总重量")
    private BigDecimal totalActualWeight;

    @Schema(description = "实际总体积")
    private BigDecimal totalActualVolume;

    @Schema(description = "装箱时间")
    private LocalDate packingDate;

    @Schema(description = "费用分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    @Schema(description = "备注")
    private String remark;
}
