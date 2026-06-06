package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.PartnerRoleSaveCommand;
import com.motiveschina.erp.application.service.PartnerRoleService;
import com.motiveschina.erp.domain.core.model.PartnerType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "合作方角色授权", description = "合作方（工厂/供应商）角色授权接口")
@RequiredArgsConstructor
public class PartnerRoleController {

    private final PartnerRoleService partnerRoleService;

    @Operation(summary = "保存合作方角色授权")
    @PostMapping("partnerRole.save")
    public void save(@Valid @RequestBody PartnerRoleSaveCommand command) {
        partnerRoleService.save(command.getPartnerId(), command.getPartnerType(), command.getRoleIds());
    }

    @Operation(summary = "根据合作方获取授权角色ID")
    @GetMapping("partnerRole.getByPartner")
    public List<Long> getByPartner(@Parameter(description = "合作方ID") @RequestParam Long partnerId,
                                   @Parameter(description = "合作方类型") @RequestParam PartnerType partnerType) {
        return partnerRoleService.getRoleIdsByPartner(partnerId, partnerType);
    }
}
