package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.purchase.ApplicationCategory;
import com.motiveschina.erp.domain.purchase.SampleCategory;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "采购调放样申请查询条件")
public class PurchaseSampleApplicationQuery {

    @Schema(description = "申请单号")
    private OrderNo no;

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "样品类别")
    private SampleCategory sampleCategory;

    @Schema(description = "申请类别")
    private ApplicationCategory applicationCategory;

    @Schema(description = "状态")
    private PurchaseSampleApplicationStatus status;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "供应商ID")
    private Long supplierId;
}