package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.vas.VasBomItemStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "VAS物料需求行简单信息")
public class VasBomItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "SKU编码")
    private String skuCode;

    @Schema(description = "用料名称")
    private String usageName;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "状态")
    private VasBomItemStatus status;

    @Schema(description = "备注")
    private String remark;
}