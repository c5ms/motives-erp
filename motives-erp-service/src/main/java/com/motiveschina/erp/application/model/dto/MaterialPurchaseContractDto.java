package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.application.model.vo.CompanyProfileVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购合同")
public class MaterialPurchaseContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "合同编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "合同状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractStatus status;

    @Schema(description = "合同文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo contractFile;

    @Schema(description = "我方公司抬头ID")
    private Long companyProfileId;

    @Schema(description = "我方公司抬头", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyProfileVo companyProfile;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款", accessMode = Schema.AccessMode.READ_ONLY)
    private ClauseVo clause;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "自定义合同号")
    private String customContractNo;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;
}

