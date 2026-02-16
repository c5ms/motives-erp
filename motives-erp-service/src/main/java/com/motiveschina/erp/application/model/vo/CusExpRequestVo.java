package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.customs.export.CusExpRequestStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "出口报关申请简要信息")
public class CusExpRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "申请编号")
    private OrderNo no;

    @Schema(description = "状态")
    private CusExpRequestStatus status;
}
