package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "核注清单查询")
public class SasInvtHeadQuery {

    @Schema(description = "清单编号")
    private String bondInvtNo;

    @Schema(description = "清单预录入统一编号")
    private String seqNo;

    @Schema(description = "备案编号")
    private String putrecNo;

    @Schema(description = "经营企业名称")
    private String bizopEtpsNm;

    @Schema(description = "申报企业名称")
    private String dclEtpsNm;
}

