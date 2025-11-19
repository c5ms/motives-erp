package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "供应商查询条件")
public class SupplierQuery {

    @Schema(description = "供应商编码")
    private String supplierCode;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "状态")
    private BizDictStatus status;

    @Schema(description = "是否停用")
    private Boolean isDisabled;
}

