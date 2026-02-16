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
@Schema(description = "客户简单信息")
public class CustomerVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "客户编码")
    private String code;

    @Schema(description = "客户名称")
    private String name;

    @Schema(description = "客户英文名称")
    private String nameEn;

    @Schema(description = "客户简称")
    private String shortName;

    @Schema(description = "所属国家")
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

