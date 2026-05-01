package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.invoice.InvoiceMatchRequestStatus;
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

    @Schema(description = "结算总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal settlementTotalAmount;

    @Schema(description = "发票合计金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal invoiceTotalAmount;

    @Schema(description = "已匹配发票总额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal matchedInvoiceTotalAmount;

    @Schema(description = "已选发票 ID")
    private List<Long> invoiceIds = new ArrayList<>();

    @Schema(description = "已选发票列表（getById 直接返回，避免前端逐个查询）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<InvoiceDto> invoices = new ArrayList<>();

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private InvoiceMatchRequestStatus status;

    @Schema(description = "明细")
    private List<InvoiceMatchRequestItemDto> items = new ArrayList<>();

    @Schema(description = "结算条目展示行（字段与选择结算单一致）", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseSettlementPickReceiptItemDto> pickReceiptItemRows = new ArrayList<>();
}
