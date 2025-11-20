package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.CustomerStatus;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "客户查询条件")
public class CustomerQuery {

    @Schema(description = "客户编码")
    private String code;

    @Schema(description = "客户名称")
    private String name;

    @Schema(description = "状态")
    private CustomerStatus status;
}


