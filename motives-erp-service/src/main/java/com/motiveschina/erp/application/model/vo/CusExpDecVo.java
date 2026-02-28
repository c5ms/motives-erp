package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.customs.export.CusExpDecStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "出口报关受理简要信息")
public class CusExpDecVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "受理编号")
    private OrderNo no;

    @Schema(description = "相关发票")
    private List<String> invoiceNos;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "状态")
    private CusExpDecStatus status;
}
