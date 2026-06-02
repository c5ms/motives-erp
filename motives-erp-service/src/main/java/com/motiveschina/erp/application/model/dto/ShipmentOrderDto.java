package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ExportOrderVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.domain.core.model.BookingProgress;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "订舱单")
public class ShipmentOrderDto {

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

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipmentDate;

    @Schema(description = "卖方ID")
    private Long companyId;

    @Schema(description = "卖方信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "买方类型")
    private BuyerType buyerType;

    @Schema(description = "买方客户ID")
    private Long buyerCustomerId;

    @Schema(description = "买方客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo buyerCustomerVo;

    @Schema(description = "买方主体ID")
    private Long buyerCompanyId;

    @Schema(description = "买方主体信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo buyerCompanyVo;

    @Schema(description = "买方工厂ID")
    private Long buyerFactoryId;

    @Schema(description = "买方工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo buyerFactoryVo;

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

    @Schema(description = "最终客户ID")
    private Long finalCustomerId;

    @Schema(description = "最终客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo finalCustomerVo;

    @Schema(description = "装柜号")
    private String loadingNo;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "出货线路")
    private BusinessMode businessMode;

    @Schema(description = "运输成本分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "装运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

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

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "贸易条款")
    private Incoterms incoterms;

    @Schema(description = "装箱时间")
    private LocalDate packingDate;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "总毛重", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalNetWeight;

    @Schema(description = "总箱数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalCarton;

    @Schema(description = "总集装箱数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalContainerQuantity;

    @Schema(description = "总体积", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalVolume;

    @Schema(description = "总价值", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalValue;

    @Schema(description = "预计总件数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalEstimatedQty;

    @Schema(description = "预计总重量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalEstimatedWeight;

    @Schema(description = "预计总体积", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalEstimatedVolume;

    @Schema(description = "实际总件数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalActualQty;

    @Schema(description = "实际总重量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalActualWeight;

    @Schema(description = "实际总体积", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalActualVolume;

    @Schema(description = "加价后总价值", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal adjustedTotalValue;

    @Schema(description = "发票号汇总", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> invoiceNos;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentOrderStatus status;

    @Schema(description = "订舱进展", accessMode = Schema.AccessMode.READ_ONLY)
    private BookingProgress bookingProgress;

    @Schema(description = "出口进展", accessMode = Schema.AccessMode.READ_ONLY)
    private ExportProgress exportProgress;

    @Schema(description = "订舱单ID")
    private Long bookingId;

    @Schema(description = "订舱单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentBookingVo bookingVo;

    @Valid
    @Schema(description = "运输成本预计")
    private List<ShipmentFeeDto> fees;

    @Schema(description = "物料装箱明细", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPackingDto> goods;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentOrderAction action;

    @Schema(description = "关联出口单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ExportOrderVo exportOrderVo;

}