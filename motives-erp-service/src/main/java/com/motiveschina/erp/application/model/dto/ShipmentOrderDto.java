package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.LogisticsAcceptanceVo;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "出运委托")
public class ShipmentOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "出运类型")
    private GoodType deliveryType;

    @Schema(description = "报关类型")
    private CustomsType customsType;

    @Schema(description = "价格条款（FOB、CIF等），创建时必填，提交后不可修改")
    private String incoterms;

    @Schema(description = "申报地海关（4位海关代码）")
    private String customMaster;

    @Schema(description = "进出境海关（4位海关代码）")
    private String ieCustom;

    @Schema(description = "启运国（出口场景：货物启运国，6位国家代码）")
    private String departureCountry;

    @Schema(description = "目的国（出口场景：货物运抵国，6位国家代码）")
    private String destinationCountry;

    @Schema(description = "报关日期")
    private LocalDate customsDate;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "买方ID")
    private Long buyerId;

    @Schema(description = "买方", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo buyer;

    @Schema(description = "卖方ID")
    private Long sellerId;

    @Schema(description = "卖方", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo seller;

    @Schema(description = "业务模式", accessMode = Schema.AccessMode.READ_ONLY)
    private BusinessMode businessMode;

    @Schema(description = "交付日期")
    private LocalDate deliveryDate;

    @Schema(description = "启运港（口岸编码）")
    private String portOfLoading;

    @Schema(description = "目的港（口岸编码）")
    private String portOfDestination;

    @Schema(description = "委托编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "发货人")
    private String shipper;

    @Schema(description = "收货人")
    private String consignee;

    @Schema(description = "收货人地址")
    private String consigneeAddress;

    @Schema(description = "通知人")
    private String notifier;

    @Schema(description = "装货联系人")
    private String loadingContact;

    @Schema(description = "总计划数量")
    private Integer totalPlanQuantity;

    @Schema(description = "总到仓数量")
    private Integer totalStockedQuantity;

    @Schema(description = "总毛重")
    private BigDecimal totalGrossWeight;

    @Schema(description = "总净重")
    private BigDecimal totalNetWeight;

    @Schema(description = "总箱数")
    private Integer totalCarton;

    @Schema(description = "总体积")
    private BigDecimal totalVolume;

    @Schema(description = "总价值")
    private BigDecimal totalValue;

    @Schema(description = "运输方式")
    private TransportType transportType;

    @Schema(description = "集装箱规格")
    private String containerType;

    @Schema(description = "集装箱数量")
    private Integer containerQuantity;

    @Schema(description = "装箱方式")
    private String packingDescription;

    @Schema(description = "装箱顺序")
    private Integer packingSequence;

    @Schema(description = "订舱箱型（LCL拼箱/FCL整箱）")
    private ContainerMode containerMode;

    @Schema(description = "预排箱号")
    private String prePackingNo;

    @Schema(description = "实际箱号")
    private String actualPackingNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "发票号（物料可编辑；大货为走货计划汇总，多条用/连接）")
    private String invoiceNo;

    @Schema(description = "货运单ID（受理后）", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deliveryOrderId;

    @Schema(description = "订舱信息", accessMode = Schema.AccessMode.READ_ONLY)
    private LogisticsAcceptanceVo logisticsAcceptanceVo;

    @Schema(description = "关务受理ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customsAcceptanceId;

    @Schema(description = "关务受理编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String customsAcceptanceNo;

    @Schema(description = "状态")
    private ShipmentOrderStatus status;

    @Schema(description = "物流状态")
    private ShipmentProgress shipmentProgress;

    @Schema(description = "报关状态")
    private CustomsProgress customsProgress;

    @Schema(description = "是否需要报关")
    private Boolean needCustoms;
}
