package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "收料单简单信息")
public class MaterialPurchaseReceiptVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "收料单编号")
    private OrderNo no;

    @Schema(description = "收料日期")
    private LocalDate receiveDate;

    @Schema(description = "状态")
    private MaterialPurchaseReceiptStatus status;

    @Schema(description = "合同编号")
    private String contractNo;
}
