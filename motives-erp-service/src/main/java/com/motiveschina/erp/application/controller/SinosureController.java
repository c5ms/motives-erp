package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.SinosureCommand;
import com.motiveschina.erp.application.model.dto.SinosureDto;
import com.motiveschina.erp.application.model.dto.SinosureBulkShipmentDto;
import com.motiveschina.erp.application.model.query.SinosureQuery;
import com.motiveschina.erp.application.service.SinosureService;
import com.motiveschina.erp.framework.web.Download;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 出口险单据控制器
 * 定位：REST入口层
 */
@RestController
@Tag(name = "出口险单据", description = "出口险单据查询、创建、保存接口")
@RequiredArgsConstructor
public class SinosureController {

    private final SinosureService sinosureService;

    @Operation(summary = "分页查询出口险单据")
    @GetMapping("sinosure.query")
    public PageResult<SinosureDto> query(@ParameterObject SinosureQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = sinosureService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "根据ID获取出口险单据")
    @GetMapping("sinosure.getById")
    public Optional<SinosureDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(sinosureService.getById(id));
    }

    @Operation(summary = "保存出口险单据（新建或更新）")
    @PostMapping("sinosure.save")
    public SinosureDto save(@RequestBody SinosureCommand command) {
        return sinosureService.save(command);
    }

    @Operation(summary = "删除出口险单据")
    @PostMapping("sinosure.delete")
    public void delete(@Parameter(description = "出口险单据ID") @RequestParam Long id) {
        sinosureService.delete(id);
    }

    @Operation(summary = "生效出口险单据（草稿→已生效）")
    @PostMapping("sinosure.effective")
    public SinosureDto effective(@Parameter(description = "出口险单据ID") @RequestParam Long id) {
        return sinosureService.effective(id);
    }

    @Operation(summary = "撤销出口险单据（已生效→草稿）")
    @PostMapping("sinosure.revoke")
    public SinosureDto revoke(@Parameter(description = "出口险单据ID") @RequestParam Long id) {
        return sinosureService.revoke(id);
    }

    @Operation(summary = "查询可关联的成衣走货计划")
    @GetMapping("sinosure.listAvailableBulkShipments")
    public List<SinosureBulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出口险单据ID") @RequestParam Long sinosureId) {
        return sinosureService.listAvailableBulkShipments(sinosureId);
    }

    @Operation(summary = "查询已关联的成衣走货计划")
    @GetMapping("sinosure.listLinkedBulkShipments")
    public List<SinosureBulkShipmentDto> listLinkedBulkShipments(@Parameter(description = "出口险单据ID") @RequestParam Long sinosureId) {
        return sinosureService.listLinkedBulkShipments(sinosureId);
    }

    @Operation(summary = "关联成衣走货计划")
    @PostMapping("sinosure.linkBulkShipments")
    public void linkBulkShipments(@Parameter(description = "出口险单据ID") @RequestParam Long sinosureId,
                                    @RequestBody List<Long> bulkShipmentIds) {
        sinosureService.linkBulkShipments(sinosureId, bulkShipmentIds);
    }

    @Operation(summary = "取消关联成衣走货计划")
    @PostMapping("sinosure.unlinkBulkShipments")
    public void unlinkBulkShipments(@Parameter(description = "出口险单据ID") @RequestParam Long sinosureId,
                                      @RequestBody List<Long> bulkShipmentIds) {
        sinosureService.unlinkBulkShipments(sinosureId, bulkShipmentIds);
    }

    @Operation(summary = "导出成衣走货计划投保清单Excel")
    @GetMapping("sinosure.exportBulkShipments")
    public Download exportBulkShipments(@Parameter(description = "出口险单据ID") @RequestParam Long sinosureId) throws Exception {
        return sinosureService.exportBulkShipments(sinosureId);
    }
}