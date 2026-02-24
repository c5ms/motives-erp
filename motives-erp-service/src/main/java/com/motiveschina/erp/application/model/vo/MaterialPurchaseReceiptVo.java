package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "收料单简单信息")
public class MaterialPurchaseReceiptVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "收料单编号")
    private OrderNo no;

    @Schema(description = "物料类别")
    private MaterialCategory materialCategory;

    @Schema(description = "收料日期")
    private LocalDate receiveDate;

    @Schema(description = "收货人")
    private String receiver;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "状态")
    private MaterialPurchaseReceiptStatus status;

}
