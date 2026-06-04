package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "运输费用")
public class TransportFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "运输委托单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long transportOrderId;

    @Schema(description = "往来账户ID", required = true)
    private Long companyId;

    @Schema(description = "往来账户", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "预估金额")
    private BigDecimal expectedAmount;

    @Schema(description = "实际金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;
}