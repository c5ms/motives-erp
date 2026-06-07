package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.shipment.material.MaterialImportOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "进口单")
public class MaterialImportOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "进口单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "往来账户")
    private Long companyId;

    @Schema(description = "往来账户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "供应商")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplierVo;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private MaterialImportOrderStatus status;

    @Schema(description = "物料进口明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialImportDto> materialImports;

    @Schema(description = "进口申报条目列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialImportEntryDto> importEntries;

    @Schema(description = "物料数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer materialCount;

    @Schema(description = "总进口数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalImportQty;

    @Schema(description = "总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private Double totalAmount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private Object action;
}
