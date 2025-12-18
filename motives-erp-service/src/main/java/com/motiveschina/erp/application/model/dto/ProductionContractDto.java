package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyProfileVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.production.ProductionContractStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工合同")
public class ProductionContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "合同编号")
    private No no;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "合同文件ID")
    private Long contractFileId;

    @Schema(description = "状态")
    private ProductionContractStatus status;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "公司抬头ID")
    private Long companyProfileId;

    @Schema(description = "公司抬头信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyProfileVo companyProfile;

    @Schema(description = "合同条款ID")
    private Long clauseId;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Valid
    @Schema(description = "合同项列表")
    private List<ProductionContractItemDto> items;
}
