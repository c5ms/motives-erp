package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialSource;
import com.motiveschina.erp.domain.shared.model.SettlementStatus;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "采购合同")
public class MaterialPurchaseContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "合同编号")
    private OrderNo no;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "合同文件ID")
    private Long contractFileId;

    @Schema(description = "合同文件信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileDto contractFile;

    @Schema(description = "状态")
    private MaterialPurchaseContractStatus status;

    @Schema(description = "结算状态", accessMode = Schema.AccessMode.READ_ONLY)
    private SettlementStatus settlementStatus;

    @Schema(description = "公司抬头ID")
    private Long companyId;

    @Schema(description = "公司抬头信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo company;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ClauseVo clause;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "物料类别")
    private MaterialCategory materialCategory;

    @Schema(description = "物料类型")
    private MaterialSource materialSource;

    @Schema(description = "采购目的")
    private MaterialRequestPurpose purpose;

    @Schema(description = "合同账期")
    private String contractTerm;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "对色光源")
    private String lightSource;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Valid
    @Schema(description = "合同项列表")
    private List<MaterialPurchaseContractItemDto> items;

    @Valid
    @Schema(description = "合同条目列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseContractEntryDto> entries;

    @Valid
    @Schema(description = "按物料汇总列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseContractSummaryDto> summaries;

    @Valid
    @Schema(description = "物料采购收料方列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseReceiverDto> receivers;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

