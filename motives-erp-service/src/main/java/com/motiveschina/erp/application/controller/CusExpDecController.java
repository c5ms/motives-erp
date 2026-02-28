package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.CusExpDecSaveDocumentCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CusExpDecDto;
import com.motiveschina.erp.application.model.dto.CusExpDecFeeDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestDto;
import com.motiveschina.erp.application.model.query.CusExpDecQuery;
import com.motiveschina.erp.application.service.CusExpDecService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "报关受理", description = "报关受理管理接口")
@RequiredArgsConstructor
public class CusExpDecController {

    private final CusExpDecService cusExpDecService;

    @Operation(summary = "创建报关受理")
    @PostMapping("cusExpDec.create")
    public CusExpDecDto create(@Parameter(description = "公司ID") @RequestParam(required = false) Long companyId) {
        return cusExpDecService.create(companyId);
    }

    @Operation(summary = "保存报关受理基本信息")
    @PostMapping("cusExpDec.save")
    public CusExpDecDto save(@Valid @RequestBody CusExpDecDto dto) {
        return cusExpDecService.save(dto);
    }

    @Operation(summary = "根据ID获取报关受理")
    @GetMapping("cusExpDec.getById")
    public Optional<CusExpDecDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return cusExpDecService.getById(id);
    }

    @Operation(summary = "分页查询报关受理")
    @GetMapping("cusExpDec.query")
    public PageResult<CusExpDecDto> query(@ParameterObject CusExpDecQuery query,
                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = cusExpDecService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "提交报关受理")
    @PostMapping("cusExpDec.submit")
    public CusExpDecDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return cusExpDecService.submit(id);
    }

    @Operation(summary = "撤销报关受理")
    @PostMapping("cusExpDec.revoke")
    public CusExpDecDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return cusExpDecService.revoke(id);
    }

    @Operation(summary = "删除报关受理")
    @PostMapping("cusExpDec.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        cusExpDecService.delete(id);
    }

    @Operation(summary = "更新报关受理费用")
    @PostMapping("cusExpDec.updateFees")
    public CusExpDecDto updateFees(@Parameter(description = "报关单ID") @RequestParam Long decId,
                                   @RequestBody List<CusExpDecFeeDto> fees) {
        return cusExpDecService.updateFees(decId, fees);
    }

    @Operation(summary = "添加报关委托")
    @PostMapping("cusExpDec.addCusExpRequests")
    public CusExpDecDto addCusExpRequests(@Parameter(description = "报关单ID") @RequestParam Long decId,
                                          @RequestBody List<Long> requestIds) {
        return cusExpDecService.addCusExpRequests(decId, requestIds);
    }

    @Operation(summary = "移除报关委托")
    @PostMapping("cusExpDec.removeCusExpRequests")
    public CusExpDecDto removeCusExpRequests(@Parameter(description = "报关单ID") @RequestParam Long decId,
                                             @RequestBody List<Long> requestIds) {
        return cusExpDecService.removeCusExpRequests(decId, requestIds);
    }

    @Operation(summary = "已关联的报关委托列表")
    @GetMapping("cusExpDec.listBoundCusExpRequests")
    public List<CusExpRequestDto> listBoundCusExpRequests(@Parameter(description = "报关单ID") @RequestParam Long decId) {
        return cusExpDecService.listBoundCusExpRequests(decId);
    }

    @Operation(summary = "可添加的报关委托列表")
    @GetMapping("cusExpDec.listAvailableCusExpRequests")
    public List<CusExpRequestDto> listAvailableCusExpRequests(@Parameter(description = "报关单ID") @RequestParam Long decId) {
        return cusExpDecService.listAvailableCusExpRequests(decId);
    }

    @Operation(summary = "报关单关联的大货出运列表")
    @GetMapping("cusExpDec.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "报关单ID") @RequestParam Long decId) {
        return cusExpDecService.listBulkShipments(decId);
    }

    @Operation(summary = "保存报关受理文档（生成后保存箱单/发票/合同/报关单文件记录）")
    @PostMapping("cusExpDec.saveDocument")
    public CusExpDecDto saveDocument(@Parameter(description = "报关受理ID") @RequestParam Long decId,
                                    @Parameter(description = "文档类型：PACKING_LIST/INVOICE/CONTRACT/CUSTOMS_FORM") @RequestParam String docType,
                                    @Valid @RequestBody CusExpDecSaveDocumentCommand command) {
        return cusExpDecService.saveDocument(decId, docType, command.getContent() != null ? command.getContent() : "");
    }
}
