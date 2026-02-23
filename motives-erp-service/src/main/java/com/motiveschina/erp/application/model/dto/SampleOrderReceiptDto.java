package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.develop.receive.SampleOrderReceiptStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "打样签收记录")
public class SampleOrderReceiptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "签收单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "打样单ID")
    private Long sampleOrderId;

    @Schema(description = "签收日期")
    private LocalDate receiptDate;

    @Schema(description = "存放仓库")
    private String warehouse;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private SampleOrderReceiptStatus status = SampleOrderReceiptStatus.DRAFT;

    @Schema(description = "数量")
    private Integer quantity;


}
