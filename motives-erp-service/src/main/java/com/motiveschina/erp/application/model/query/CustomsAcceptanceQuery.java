package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.shipment.customs.CustomsAcceptanceStatus;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.CustomsType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Schema(description = "关务受理查询")
public class CustomsAcceptanceQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "报关类型")
    private CustomsType customsType;

    @Schema(description = "状态")
    private CustomsAcceptanceStatus status;

    @Schema(description = "起运港")
    private String portOfLoading;

    @Schema(description = "目的港")
    private String portOfDestination;

    @Schema(description = "创建日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createAtStart;

    @Schema(description = "创建日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createAtEnd;
}
