package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加贸手册简单信息")
public class SasNptsEmlHeadVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "手册编号")
    private String emlNo;

    @Schema(description = "手册类型")
    private String emlType;

    @Schema(description = "经营单位名称")
    private String bizopEtpsNm;
}
