package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.ExportOrderVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.domain.core.model.BookingProgress;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "成衣走货单")
public class ShipmentOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "成衣走货单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "出货日期")
    private LocalDate shipmentDate;

    @Schema(description = "出货账户ID")
    private Long companyId;

    @Schema(description = "出货账户", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "国外买方ID")
    private Long overseasBuyerCompanyId;

    @Schema(description = "国外买方", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo overseasBuyerCompanyVo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customerVo;

    @Schema(description = "装柜号")
    private String loadingNo;

    @Schema(description = "出货线路")
    private BusinessMode businessMode;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "贸易条款")
    private Incoterms incoterms;

    @Schema(description = "运输方式")
    private String transportType;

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

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private ShipmentOrderAction action;

    @Schema(description = "关联出口单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ExportOrderVo exportOrderVo;
}
