package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.invoice.InvoiceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "发票查询条件")
public class InvoiceQuery {

    @Schema(description = "发票编号")
    private String invoiceNo;

    @Schema(description = "购买方名称")
    private String buyName;

    @Schema(description = "销售方名称")
    private String sellName;

    /** 排除的发票主键（如本登记已选中的不再出现在待选列表） */
    @Schema(description = "排除的发票 ID 列表")
    private List<Long> excludeIds;

    @Schema(description = "状态筛选")
    private InvoiceStatus status;

    @Schema(description = "仅返回余量大于 0 的发票")
    private Boolean surplusPositiveOnly;

}

