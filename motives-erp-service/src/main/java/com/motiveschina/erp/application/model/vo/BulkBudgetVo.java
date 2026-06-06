package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.budget.BulkBudgetStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货预算简单信息")
public class BulkBudgetVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "预算编号")
    private OrderNo no;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "款名")
    private String styleName;

    @Schema(description = "状态")
    private BulkBudgetStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "面料费")
    private java.math.BigDecimal fabricFee;

    @Schema(description = "辅料费")
    private java.math.BigDecimal accessoryFee;

    @Schema(description = "汇率")
    private java.math.BigDecimal exchangeRate;

    @Schema(description = "税率")
    private java.math.BigDecimal taxRate;
}
