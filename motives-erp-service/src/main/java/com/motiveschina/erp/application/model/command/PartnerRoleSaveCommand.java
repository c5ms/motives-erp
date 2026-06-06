package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.PartnerType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "合作方角色授权保存命令")
public class PartnerRoleSaveCommand {

    @NotNull
    @Schema(description = "合作方ID")
    private Long partnerId;

    @NotNull
    @Schema(description = "合作方类型")
    private PartnerType partnerType;

    @Schema(description = "角色ID列表")
    private List<Long> roleIds;
}
