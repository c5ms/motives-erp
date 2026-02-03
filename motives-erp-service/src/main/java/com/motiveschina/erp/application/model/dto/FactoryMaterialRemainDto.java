package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产核料单")
public class FactoryMaterialRemainDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @NotNull
    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @NotNull
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotBlank
    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private FactoryMaterialRemainStatus status;

    @Valid
    @Schema(description = "核料计划(排产列表)")
    private List<FactoryMaterialRemainderDto> remainders;

    @Valid
    @Schema(description = "核料明细(按库存)")
    private List<FactoryMaterialRemainderItemDto> items;

    @Schema(description = "关联的大货出运单ID")
    private Long bulkShipmentId;

    @Schema(description = "关联的大货出运单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkShipmentNo;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

