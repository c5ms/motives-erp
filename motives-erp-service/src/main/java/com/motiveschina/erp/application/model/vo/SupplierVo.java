package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "供应商简单信息")
public class SupplierVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "供应商英文名称")
    private String nameEn;

    @Schema(description = "供应商代码")
    private String code;

    @Schema(description = "供应商简称")
    private String shortName;

    @Schema(description = "所在国家")
    private String country;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "状态")
    private PartnerStatus status;
}
