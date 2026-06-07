package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.MaterialReceiptAction;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.PurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.PurchaseSettlementVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.core.model.SettlementProgress;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物料收货单")
public class MaterialReceiptDto {

    @Schema(description = "ID")
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "订单编号，创建时必填")
    private OrderNo orderNo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "采购单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long purchaseOrderId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseOrderVo purchaseOrder;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseSettlementVo purchaseSettlement;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "来源出运单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkShipmentOrderId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "来源出运单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkShipmentOrderNo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "来源进口单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long importOrderId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "来源进口单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String importOrderNo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "供应商ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long supplierId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "客户ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "往来账户ID（公司ID）", accessMode = Schema.AccessMode.READ_ONLY)
    private Long companyId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "往来账户（公司信息）", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "物料类型", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory materialCategory;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "采购用途", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchasePurpose purpose;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialReceiptStatus status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "结算进度", accessMode = Schema.AccessMode.READ_ONLY)
    private SettlementProgress settlementProgress;

    @Schema(description = "收料人")
    private String receiver;

    @Schema(description = "批次日期")
    private LocalDate batchDate;

    @Schema(description = "备注")
    private String remark;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "收料单条目列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialBatchDto> items;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "发货信息", accessMode = Schema.AccessMode.READ_ONLY)
    private List<DeliveryInfo> deliveryInfos;

    @Data
    @Schema(description = "发货信息")
    public static class DeliveryInfo {

        @Schema(description = "工厂ID")
        private Long factoryId;

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        @Schema(description = "工厂名称", accessMode = Schema.AccessMode.READ_ONLY)
        private String factoryName;

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        @Schema(description = "工厂默认地址", accessMode = Schema.AccessMode.READ_ONLY)
        private String defaultAddress;

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        @Schema(description = "工厂默认联系人", accessMode = Schema.AccessMode.READ_ONLY)
        private String defaultContact;

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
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
    private MaterialReceiptAction action;
}
