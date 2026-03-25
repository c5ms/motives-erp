package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "发票匹配登记")
public class InvoiceMatchRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "单据编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "供应商")
    private Long supplierId;

    @Schema(description = "供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "入库合计金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receiptTotalAmount;

    @Schema(description = "发票合计金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal invoiceTotalAmount;

    @Schema(description = "已选发票 ID")
    private List<Long> invoiceIds = new ArrayList<>();

    @Schema(description = "已选结算项 ID（settlement_request_item）")
    private List<Long> settlementItemIds = new ArrayList<>();

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private InvoiceMatchRequestStatus status;

    @Schema(description = "明细", accessMode = Schema.AccessMode.READ_ONLY)
    private List<InvoiceMatchRequestItemDto> items = new ArrayList<>();
}
