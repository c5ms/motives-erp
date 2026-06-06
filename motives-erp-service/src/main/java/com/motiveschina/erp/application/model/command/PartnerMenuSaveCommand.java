package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.core.model.PartnerType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "合作方菜单授权保存命令")
public class PartnerMenuSaveCommand {

    @NotNull
    @Schema(description = "合作方ID")
    private Long partnerId;

    @NotNull
    @Schema(description = "合作方类型")
    private PartnerType partnerType;

    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}
