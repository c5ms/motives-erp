package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.FactoryMaterialReturnStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "工厂核料单查询条件")
public class FactoryMaterialReturnQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "核料单编号")
    private String no;

    @Schema(description = "核料日期开始")
    private LocalDate verifyDateStart;

    @Schema(description = "核料日期结束")
    private LocalDate verifyDateEnd;

    @Schema(description = "状态")
    private FactoryMaterialReturnStatus status;
}
