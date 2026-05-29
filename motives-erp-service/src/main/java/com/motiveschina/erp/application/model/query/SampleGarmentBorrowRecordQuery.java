package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sample.borrow.SampleGarmentBorrowRecordType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "样衣借出操作记录查询条件")
public class SampleGarmentBorrowRecordQuery {

    @Schema(description = "借样单ID")
    private Long borrowId;

    @Schema(description = "借样单号模糊匹配")
    private String borrowNoKeyword;

    @Schema(description = "款号模糊匹配")
    private String styleNoKeyword;

    @Schema(description = "借样人模糊匹配")
    private String borrowerKeyword;

    @Schema(description = "操作时间起")
    private LocalDateTime operationTimeFrom;

    @Schema(description = "操作时间止")
    private LocalDateTime operationTimeTo;

    @Schema(description = "操作类型")
    private SampleGarmentBorrowRecordType operationType;
}
