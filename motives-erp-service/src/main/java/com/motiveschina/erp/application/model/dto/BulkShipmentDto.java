package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentDeliveryStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentMaterialRemainStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.common.shipment.TransportType;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "大货出运单")
public class BulkShipmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "出运单编号")
    private No no;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "品名")
    private List<String> productNames;

    @Schema(description = "款号")
    private List<String> styleNos;

    @Schema(description = "总件数")
    private Integer quantity;

    @Schema(description = "总毛重")
    private BigDecimal grossWeight;

    @Schema(description = "总净重")
    private BigDecimal netWeight;

    @Schema(description = "实际走货船期")
    private LocalDate actualShipDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "运输类型")
    private TransportType transportType;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentStatus status;

    @Schema(description = "出运状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentDeliveryStatus deliveryStatus;

    @Schema(description = "核料状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentMaterialRemainStatus materialRemainStatus;

    @Valid
    @Schema(description = "走货明细")
    private List<BulkShipmentItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
