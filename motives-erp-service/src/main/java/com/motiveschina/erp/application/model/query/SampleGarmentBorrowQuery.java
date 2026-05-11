package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.sample.BorrowObjectType;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "样衣借样单查询条件")
public class SampleGarmentBorrowQuery {

    @Schema(description = "借样单号，模糊匹配")
    private String noKeyword;

    @Schema(description = "状态")
    private SampleGarmentBorrowStatus status;

    @Schema(description = "借样人，模糊匹配")
    private String borrowerKeyword;

    @Schema(description = "借样对象")
    private BorrowObjectType borrowObject;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "借样日期开始")
    private LocalDate borrowDateFrom;

    @Schema(description = "借样日期结束")
    private LocalDate borrowDateTo;

    @Schema(description = "归还日期开始")
    private LocalDate returnDueDateFrom;

    @Schema(description = "归还日期结束")
    private LocalDate returnDueDateTo;

    @Schema(description = "是否超期")
    private Boolean overdue;

    @Schema(description = "样衣库存ID（用于查询借样记录）")
    private Long stockId;
}