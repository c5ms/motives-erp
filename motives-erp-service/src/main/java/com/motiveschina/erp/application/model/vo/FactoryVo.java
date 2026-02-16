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
@Schema(description = "工厂简单信息")
public class FactoryVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "工厂名称")
    private String name;

    @Schema(description = "工厂英文名称")
    private String nameEn;

    @Schema(description = "工厂编码")
    private String code;

    @Schema(description = "工厂简称")
    private String shortName;

    @Schema(description = "所在国家")
    private String country;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "生产联系人")
    private String productionContact;

    @Schema(description = "状态")
    private PartnerStatus status;
}
