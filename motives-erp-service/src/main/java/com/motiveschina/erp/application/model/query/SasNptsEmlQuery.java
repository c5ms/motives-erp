package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加贸手册查询")
public class SasNptsEmlQuery {

    @Schema(description = "预录入统一编号")
    private String seqNo;

    @Schema(description = "手册编号")
    private String emlNo;

    @Schema(description = "经营企业名称")
    private String bizopEtpsNm;
}
