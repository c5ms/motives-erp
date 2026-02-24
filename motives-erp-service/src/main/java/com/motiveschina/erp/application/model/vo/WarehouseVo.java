package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "仓库简单信息")
public class WarehouseVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "仓库名称")
    private String name;

    @Schema(description = "仓库英文名称")
    private String nameEn;

    @Schema(description = "仓库简称")
    private String shortName;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "英文地址")
    private String addressEn;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "仓库类型")
    private WarehouseType type;

    @Schema(description = "状态")
    private PartnerStatus status;
}

