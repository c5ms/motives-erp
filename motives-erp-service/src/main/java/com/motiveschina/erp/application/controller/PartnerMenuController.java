package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.PartnerMenuSaveCommand;
import com.motiveschina.erp.application.service.PartnerMenuService;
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
@Tag(name = "合作方菜单授权", description = "合作方（工厂/供应商）菜单授权接口")
@RequiredArgsConstructor
public class PartnerMenuController {

    private final PartnerMenuService partnerMenuService;

    @Operation(summary = "保存合作方菜单授权")
    @PostMapping("partnerMenu.save")
    public void save(@Valid @RequestBody PartnerMenuSaveCommand command) {
        partnerMenuService.save(command.getPartnerId(), command.getPartnerType(), command.getMenuIds());
    }

    @Operation(summary = "根据合作方获取授权菜单ID")
    @GetMapping("partnerMenu.getByPartner")
    public List<Long> getByPartner(@Parameter(description = "合作方ID") @RequestParam Long partnerId,
                                   @Parameter(description = "合作方类型") @RequestParam PartnerType partnerType) {
        return partnerMenuService.getMenuIdsByPartner(partnerId, partnerType);
    }
}
