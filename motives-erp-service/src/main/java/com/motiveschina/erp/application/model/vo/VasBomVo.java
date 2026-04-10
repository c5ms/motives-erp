package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.vas.VasBomStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "VAS物料清单简单信息")
public class VasBomVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "VAS清单编号")
    private OrderNo no;

    @Schema(description = "状态")
    private VasBomStatus status;
}