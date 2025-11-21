package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "供应商查询条件")
public class SupplierQuery {

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "供应商简称")
    private String shortName;

    @Schema(description = "是否面料供应商")
    private Boolean isFabric;

    @Schema(description = "是否辅料供应商")
    private Boolean isAccessory;

    @Schema(description = "所属国家")
    private String country;

    @Schema(description = "所属地区")
    private String region;

    @Schema(description = "供应商类别")
    private String category;

    @Schema(description = "供应商来源")
    private String source;

    @Schema(description = "供应商性质")
    private String nature;

    @Schema(description = "是否GRS认证")
    private Boolean isGrsCertification;

    @Schema(description = "是否海外")
    private Boolean isOversea;

    @Schema(description = "供应商状态")
    private PartnerStatus status;
}

