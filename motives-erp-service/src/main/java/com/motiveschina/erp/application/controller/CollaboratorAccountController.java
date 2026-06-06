package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.CollaboratorAccountDto;
import com.motiveschina.erp.application.model.query.CollaboratorAccountQuery;
import com.motiveschina.erp.application.service.CollaboratorAccountService;
import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "协同账号管理", description = "协同账号的管理接口")
@RequiredArgsConstructor
public class CollaboratorAccountController {

    private final CollaboratorAccountService collaboratorAccountService;

    @Operation(summary = "保存")
    @PostMapping("collaboratorAccount.save")
    public CollaboratorAccountDto save(@Valid @RequestBody CollaboratorAccountDto dto) {
        return collaboratorAccountService.save(dto);
    }

    @Operation(summary = "启用")
    @PostMapping("collaboratorAccount.enable")
    public CollaboratorAccountDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return collaboratorAccountService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("collaboratorAccount.disable")
    public CollaboratorAccountDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return collaboratorAccountService.disable(id);
    }

    @Operation(summary = "重置密码")
    @PostMapping("collaboratorAccount.resetPassword")
    public CollaboratorAccountDto resetPassword(@Parameter(description = "ID") @RequestParam Long id,
                                                @Parameter(description = "新密码") @RequestParam String newPassword) {
        return collaboratorAccountService.resetPassword(id, newPassword);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("collaboratorAccount.getById")
    public Optional<CollaboratorAccountDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return collaboratorAccountService.getById(id);
    }

    @Operation(summary = "根据合作方获取")
    @GetMapping("collaboratorAccount.getByPartner")
    public Optional<CollaboratorAccountDto> getByPartner(@Parameter(description = "合作方ID") @RequestParam Long partnerId,
                                                          @Parameter(description = "合作方类型") @RequestParam PartnerType partnerType) {
        return collaboratorAccountService.getByPartner(partnerId, partnerType);
    }

    @Operation(summary = "根据合作方批量获取")
    @GetMapping("collaboratorAccount.listByPartners")
    public List<CollaboratorAccountDto> listByPartners(@Parameter(description = "合作方类型") @RequestParam PartnerType partnerType,
                                                       @Parameter(description = "合作方ID列表") @RequestParam List<Long> partnerIds) {
        return collaboratorAccountService.listByPartnerIds(partnerType, partnerIds);
    }

    @Operation(summary = "分页查询")
    @GetMapping("collaboratorAccount.query")
    public PageResult<CollaboratorAccountDto> query(@ParameterObject CollaboratorAccountQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = collaboratorAccountService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("collaboratorAccount.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        collaboratorAccountService.delete(id);
    }
}
