package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ContainerMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.shipment.brokerage.ShipmentBookingStatus;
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

    @Schema(description = "出货账户ID")
    private Long companyId;

    @Schema(description = "出货账户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "出货线路")
    private BusinessMode businessMode;

    @Schema(description = "货物类型", accessMode = Schema.AccessMode.READ_ONLY)
    private GoodType goodType;

    @Schema(description = "发票号列表")
    private List<String> invoiceNos;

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

    @Schema(description = "收货方类型")
    private ConsigneeType consigneeType;

    @Schema(description = "收货方客户ID")
    private Long consigneeCustomerId;

    @Schema(description = "收货方客户")
    private CustomerVo consigneeCustomerVo;

    @Schema(description = "收货方工厂ID")
    private Long consigneeFactoryId;

    @Schema(description = "收货方工厂")
    private FactoryVo consigneeFactoryVo;

    @Schema(description = "最终客户ID")
    private Long finalCustomerId;

    @Schema(description = "最终客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo finalCustomerVo;

    @Schema(description = "通知人")
    private String notifier;

    @Schema(description = "到仓日期")
    private LocalDate warehouseDate;

    @Schema(description = "进仓编号")
    private String warehouseNo;

    @Schema(description = "进仓地址")
    private String warehouseAddress;

    @Schema(description = "付款方式", accessMode = Schema.AccessMode.READ_ONLY)
    private String paymentMethod;

    @Schema(description = "贸易术语", accessMode = Schema.AccessMode.READ_ONLY)
    private Incoterms incoterms;

    @Schema(description = "箱型")
    private String containerType;

    @Schema(description = "箱量")
    private Integer containerQuantity;

    @Schema(description = "箱装")
    private ContainerMode containerMode;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "装箱时间")
    private LocalDate packingDate;

    @Schema(description = "提单号")
    private String billOfLadingNo;

    @Schema(description = "离装运港时间")
    private LocalDate departureDate;

    @Schema(description = "费用分摊方式")
    private FeeAllocationMethod feeAllocationMethod;

    @Schema(description = "订舱说明")
    private String bookingInstruction;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "预估总数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalEstimatedQty;

    @Schema(description = "预估总重量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalEstimatedWeight;

    @Schema(description = "预估总体积", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalEstimatedVolume;

    @Schema(description = "实际总数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalActualQty;

    @Schema(description = "实际总重量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalActualWeight;

    @Schema(description = "实际总体积", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalActualVolume;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentBookingStatus status;

    @Valid
    @Schema(description = "运输成本预计")
    private List<ShipmentFeeDto> fees;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private Object action;
}
