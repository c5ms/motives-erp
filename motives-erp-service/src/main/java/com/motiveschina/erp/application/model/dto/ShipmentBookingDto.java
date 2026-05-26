package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "出运订舱单")
public class ShipmentBookingDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "订舱单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "品名中文")
    private String productName;

    @Schema(description = "品名外文")
    private String productNameEn;

    @Schema(description = "发票号列表")
    private List<String> invoiceNos;

    @Schema(description = "装运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "收货方类型")
    private ConsigneeType consigneeType;

    @Schema(description = "收货方客户ID")
    private Long consigneeCustomerId;

    @Schema(description = "收货方客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo consigneeCustomerVo;

    @Schema(description = "收货方工厂ID")
    private Long consigneeFactoryId;

    @Schema(description = "收货方工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo consigneeFactoryVo;

    @Schema(description = "收货人")
    private String consignee;

    @Schema(description = "收货人外文")
    private String consigneeEn;

    @Schema(description = "收货人地址")
    private String consigneeAddress;

    @Schema(description = "通知人")
    private String notifier;

    @Schema(description = "装运联系人")
    private String loadingContact;

    @Schema(description = "到仓日期")
    private LocalDate warehouseDate;

    @Schema(description = "交货日期")
    private LocalDate deliveryDate;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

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

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentBookingStatus status;

    @Valid
    @Schema(description = "运输成本预计")
    private List<ShipmentFeeDto> fees;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "关联出运单列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ShipmentOrderDto> shipmentOrders;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private Object action;
}
