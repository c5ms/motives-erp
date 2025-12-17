package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.application.model.vo.CompanyProfileVo;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.domain.production.ProductionContractStatus;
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
@Schema(description = "加工合同")
public class ProductionContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "合同编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "合同文件", accessMode = Schema.AccessMode.READ_ONLY)
    private SysFileVo contractFile;

    @Schema(description = "合同状态", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionContractStatus status;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "总价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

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
}
