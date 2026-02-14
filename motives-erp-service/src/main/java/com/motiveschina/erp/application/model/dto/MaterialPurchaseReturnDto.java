package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购退料单")
public class MaterialPurchaseReturnDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "退料单编号")
    private No no;

    @Schema(description = "退料日期", required = true)
    private LocalDate returnDate;

    @Schema(description = "退料原因", required = true)
    private String reason;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "收料单ID，创建时必填")
    private Long receiptId;

    @Schema(description = "收料单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseReceiptVo receipt;

    @Schema(description = "状态")
    private MaterialPurchaseReturnStatus status;

    @Valid
    @Schema(description = "退料单条目列表")
    private List<MaterialPurchaseReturnItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
