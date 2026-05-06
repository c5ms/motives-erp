package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.purchase.request.PurchaseRequestStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料采购申请单简单信息")
public class PurchaseRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购单号")
    private OrderNo no;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private PurchaseRequestStatus status;
}
