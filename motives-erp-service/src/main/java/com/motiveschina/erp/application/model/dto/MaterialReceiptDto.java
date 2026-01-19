package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.purchase.receipt.MaterialReceiptStatus;
import com.motiveschina.erp.domain.purchase.receipt.MaterialReceiptType;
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
@Schema(description = "收料单")
public class MaterialReceiptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "收料类型", required = true)
    private MaterialReceiptType type;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "收料地址")
    private String receiveAddress;

    @Schema(description = "收料单编号")
    private No no;

    @Schema(description = "收料日期", required = true)
    private LocalDate receiveDate;

    @Schema(description = "收料人")
    private String receiver;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private MaterialReceiptStatus status;

    @Valid
    @Schema(description = "收料单条目列表")
    private List<MaterialReceiptItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
