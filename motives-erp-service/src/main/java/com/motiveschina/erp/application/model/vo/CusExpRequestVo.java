package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.customs.export.CusExpRequestStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "出口报关申请简要信息")
public class CusExpRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "申请编号")
    private OrderNo no;

    @Schema(description = "相关发票")
    private List<String> invoiceNos;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "报关单（草稿）ID")
    private Long cusExpDecId;

    @Schema(description = "状态")
    private CusExpRequestStatus status;
}
