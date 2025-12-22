package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购合同简单信息")
public class MaterialPurchaseContractVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "合同编号")
    private No no;

    @Schema(description = "自定义合同号")
    private String customContractNo;
}
