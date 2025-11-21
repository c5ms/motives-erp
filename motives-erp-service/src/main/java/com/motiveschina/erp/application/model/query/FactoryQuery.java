package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工厂查询条件")
public class FactoryQuery {

    @Schema(description = "加工厂名称")
    private String name;

    @Schema(description = "加工厂简称")
    private String shortName;

    @Schema(description = "所属国家")
    private String country;

    @Schema(description = "所属地区")
    private String region;

    @Schema(description = "加工厂类别")
    private String type;

    @Schema(description = "是否海外")
    private Boolean isOversea;

    @Schema(description = "进出口权")
    private Boolean importExportRight;

    @Schema(description = "加工厂状态")
    private PartnerStatus status;
}

