package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.warehouse.WarehouseType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "仓库")
public class WarehouseDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "仓库名称不能为空")
    @Size(max = 200, message = "仓库名称长度不能超过200个字符")
    @Schema(description = "仓库名称")
    private String name;

    @Size(max = 200, message = "仓库英文名称长度不能超过200个字符")
    @Schema(description = "仓库英文名称")
    private String nameEn;

    @NotBlank(message = "仓库简称不能为空")
    @Size(max = 100, message = "仓库简称长度不能超过100个字符")
    @Schema(description = "仓库简称")
    private String shortName;

    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "英文地址长度不能超过500个字符")
    @Schema(description = "英文地址")
    private String addressEn;

    @Size(max = 100, message = "联系人长度不能超过100个字符")
    @Schema(description = "联系人")
    private String contactName;

    @Size(max = 50, message = "联系电话长度不能超过50个字符")
    @Schema(description = "联系电话")
    private String contactPhone;

    @Size(max = 2000, message = "备注长度不能超过2000个字符")
    @Schema(description = "备注")
    private String remark;

    @NotNull(message = "仓库类型不能为空")
    @Schema(description = "仓库类型")
    private WarehouseType type;

    @Schema(description = "工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private Long factoryId;

    @Schema(description = "工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "货代ID")
    private Long forwarderId;

    @Schema(description = "货代", accessMode = Schema.AccessMode.READ_ONLY)
    private ForwarderVo forwarder;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PartnerStatus status;
}
