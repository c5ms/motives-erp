package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentCategory;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentMaterialRemainStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRole;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentTransportType;
import com.motiveschina.erp.domain.shared.model.PartnerType;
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

    @Schema(description = "分类")
    private BulkShipmentCategory category;

    @Schema(description = "品名（中文）")
    private String productNameCn;

    @Schema(description = "品名（英文）")
    private String productNameEn;

    @Schema(description = "发货人")
    private PartnerInfoDto shipper;

    @Schema(description = "收货人")
    private PartnerInfoDto consignee;

    @Schema(description = "通知人")
    private PartnerInfoDto notifier;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "合作方信息")
    public static class PartnerInfoDto {
        @Schema(description = "类型")
        private PartnerType type;

        @Schema(description = "ID")
        private Long id;

        @Schema(description = "名称")
        private String name;

        @Schema(description = "电话")
        private String phone;

        @Schema(description = "地址")
        private String address;
    }

    @Schema(description = "起运地")
    private String originPort;

    @Schema(description = "目的港")
    private String destinationPort;

    @Schema(description = "总件数")
    private Integer quantity;

    @Schema(description = "总毛重")
    private BigDecimal grossWeight;

    @Schema(description = "抵运日期")
    private LocalDate arrivalDate;

    @Schema(description = "到仓日期")
    private LocalDate departureDate;

    @Schema(description = "总箱数")
    private Integer totalBoxes;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "运输类型")
    private BulkShipmentTransportType transportType;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "是否分票报关")
    private Boolean isSplitDeclaration;

    @Schema(description = "是否合票出单")
    private Boolean isCombinedBill;

    @Schema(description = "装箱时间")
    private LocalDate packingDate;

    @Schema(description = "集装箱规格")
    private String packingType;

    @Schema(description = "集装箱数量")
    private Integer packingQuantity;

    @Schema(description = "货物装箱方式")
    private String packingMethod;

    @Schema(description = "货物包装方式")
    private String packingPacking;

    @Schema(description = "装货联系人")
    private String loadingContact;

    @Schema(description = "装货联系电话")
    private String loadingPhone;

    @Schema(description = "费用承担方")
    private BulkShipmentRole costBearer;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentStatus status;

    @Schema(description = "核料状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentMaterialRemainStatus materialRemainStatus;

    @Valid
    @Schema(description = "出运明细")
    private List<BulkShipmentItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

