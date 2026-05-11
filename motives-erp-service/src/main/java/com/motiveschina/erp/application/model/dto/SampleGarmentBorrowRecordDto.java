package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRecordType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "样衣借样操作记录")
public class SampleGarmentBorrowRecordDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "借样单ID")
    private Long borrowId;

    @Schema(description = "借样单号")
    private String borrowNo;

    @Schema(description = "借样人")
    private String borrower;

    @Schema(description = "借样明细ID")
    private Long borrowItemId;

    @Schema(description = "库存ID")
    private Long stockId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "操作类型")
    private SampleGarmentBorrowRecordType operationType;

    @Schema(description = "操作数量")
    private Integer qty;

    @Schema(description = "操作备注")
    private String remark;

    @Schema(description = "操作时间")
    private LocalDateTime operationTime;

    @Schema(description = "操作人姓名")
    private String operatorName;
}