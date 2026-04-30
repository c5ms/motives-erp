package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.MaterialPurchaseReceiptAction;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptInvoiceStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchasePurpose;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "采购收料单")
public class MaterialPurchaseReceiptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "收料单编号")
    private OrderNo no;

    @Schema(description = "合同编号，创建时必填")
    private OrderNo contractNo;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractVo contract;

    @Schema(description = "状态")
    private MaterialPurchaseReceiptStatus status;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "已对应发票金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal invoicedAmount;

    @Schema(description = "开票状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseReceiptInvoiceStatus invoiceStatus;

    @Schema(description = "采购用途")
    private MaterialPurchasePurpose purpose;

    @Schema(description = "收料人")
    private String receiver;

    @Schema(description = "批次日期")
    private LocalDate batchDate;

    @Schema(description = "备注")
    private String remark;

    @Valid
    @Schema(description = "收料单条目列表")
    private List<MaterialPurchaseReceiptItemDto> items;

    @Schema(description = "发货信息")
    private List<DeliveryInfo> deliveryInfos;

    @Data
    @Schema(description = "发货信息")
    public static class DeliveryInfo {

        @Schema(description = "工厂ID")
        private Long factoryId;

        @Schema(description = "工厂名称", accessMode = Schema.AccessMode.READ_ONLY)
        private String factoryName;

        @Schema(description = "工厂默认地址", accessMode = Schema.AccessMode.READ_ONLY)
        private String defaultAddress;

        @Schema(description = "工厂默认联系人", accessMode = Schema.AccessMode.READ_ONLY)
        private String defaultContact;

        @Schema(description = "工厂默认电话", accessMode = Schema.AccessMode.READ_ONLY)
        private String defaultPhone;

        @Schema(description = "发货地址")
        private String deliveryAddress;

        @Schema(description = "发货联系人")
        private String deliveryContact;

        @Schema(description = "发货联系电话")
        private String deliveryPhone;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseReceiptAction action;

}
