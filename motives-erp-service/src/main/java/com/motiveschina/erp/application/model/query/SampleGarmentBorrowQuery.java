package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowStatus;
import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowTarget;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "样衣借出单据查询条件")
public class SampleGarmentBorrowQuery {

    @Schema(description = "借样单号模糊匹配")
    private String noKeyword;

    @Schema(description = "单据状态")
    private SampleGarmentBorrowStatus status;

    @Schema(description = "借样对象类型")
    private SampleGarmentBorrowTarget borrowTarget;
}
