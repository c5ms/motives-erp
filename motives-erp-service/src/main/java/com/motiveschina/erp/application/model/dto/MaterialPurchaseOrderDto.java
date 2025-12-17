package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyProfileVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrderStatus;
import com.motiveschina.erp.domain.purchase.PurchasePurpose;
import com.motiveschina.erp.domain.purchase.PurchaseType;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购订单")
public class MaterialPurchaseOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "供应商ID")
    @NotNull
    private Long supplierId;

    @Schema(description = "供应商信息")
    private SupplierVo supplier;

    @Schema(description = "交期")
    @NotNull
    private LocalDate deliveryDate;

    @Schema(description = "款号")
    @NotNull
    private String styleNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "公司抬头ID")
    private Long companyProfileId;

    @Schema(description = "公司抬头信息")
    private CompanyProfileVo companyProfile;

    @Schema(description = "税率")
    @NotNull
    private BigDecimal taxRate;

    @Schema(description = "自定义合同号")
    private String customContractNo;

    @Schema(description = "币种")
    @NotNull
    private String currency;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "采购类型")
    @NotNull
    private PurchaseType purchaseType;

    @Schema(description = "物料类型")
    @NotNull
    private MaterialCategory materialCategory;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "采购目的")
    @NotNull
    private PurchasePurpose purpose;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "状态")
    private MaterialPurchaseOrderStatus status;

    @Schema(description = "合同状态")
    private MaterialPurchaseContractStatus contractStatus;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

