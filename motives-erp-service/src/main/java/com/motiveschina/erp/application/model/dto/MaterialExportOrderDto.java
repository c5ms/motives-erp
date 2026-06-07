package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.MaterialExportOrderAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ExportOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.domain.core.model.BookingProgress;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.shipment.logistics.MaterialExportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物料出口单")
public class MaterialExportOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "出口单编号", accessMode = Schema.AccessMode.READ_ONLY)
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

    @Schema(description = "出货线路")
    private BusinessMode businessMode;

    @Schema(description = "贸易条款")
    private Incoterms incoterms;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "运输方式")
    private String transportType;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialExportOrderStatus status;

    @Schema(description = "订舱进展", accessMode = Schema.AccessMode.READ_ONLY)
    private BookingProgress bookingProgress;

    @Schema(description = "报关进展", accessMode = Schema.AccessMode.READ_ONLY)
    private ExportProgress exportProgress;

    @Schema(description = "订舱单ID")
    private Long bookingId;

    @Schema(description = "订舱单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentBookingVo bookingVo;

    @Schema(description = "物料装箱明细", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPackingDto> goods;

    @Schema(description = "关联出口单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ExportOrderVo exportOrderVo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialExportOrderAction action;
}
