package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.TechnicManualConverter;
import com.motiveschina.erp.application.model.command.TechnicManualDescriptionCommand;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.TechnicManualDto;
import com.motiveschina.erp.application.model.query.TechnicManualQuery;
import com.motiveschina.erp.application.service.TechnicManualService;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "工艺管理", description = "工艺书的管理接口")
@RequiredArgsConstructor
public class TechnicManualController {

    private final TechnicManualService technicManualService;
    private final TechnicManualConverter technicManualConverter;
    private final BulkOrderConverter bulkOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("technicManual.save")
    public TechnicManualDto save(@Validated @RequestBody TechnicManualDto dto) {
        var technicManual = technicManualService.save(dto);
        return technicManualConverter.toDto(technicManual);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("technicManual.getById")
    public Optional<TechnicManualDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return technicManualConverter.toDto(id);
    }

    @Operation(summary = "根据编号获取")
    @GetMapping("technicManual.getByNo")
    public Optional<TechnicManualDto> getByNo(@Parameter(description = "编号") @RequestParam No no) {
        return technicManualConverter.toDtoByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("technicManual.query")
    public PageResult<TechnicManualDto> query(@ParameterObject TechnicManualQuery query,
                                              @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = technicManualService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(technicManualConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("technicManual.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        technicManualService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("technicManual.submit")
    public TechnicManualDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var technicManual = technicManualService.submit(id);
        return technicManualConverter.toDto(technicManual);
    }

    @Operation(summary = "添加订单")
    @PostMapping("technicManual.addOrders")
    public TechnicManualDto addOrders(@Parameter(description = "工艺书ID") @RequestParam Long technicManualId,
                                      @RequestBody List<Long> orderIds) {
        var technicManual = technicManualService.addOrders(technicManualId, orderIds);
        return technicManualConverter.toDto(technicManual);
    }

    @Operation(summary = "移除订单")
    @PostMapping("technicManual.removeOrders")
    public TechnicManualDto removeOrders(@Parameter(description = "工艺书ID") @RequestParam Long technicManualId,
                                          @RequestBody List<Long> orderIds) {
        var technicManual = technicManualService.removeOrders(technicManualId, orderIds);
        return technicManualConverter.toDto(technicManual);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("technicManual.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "工艺书ID") @RequestParam Long technicManualId) {
        return technicManualService.listAvailableOrders(technicManualId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("technicManual.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(@Parameter(description = "工艺书ID") @RequestParam Long technicManualId) {
        return technicManualService.listBoundOrders(technicManualId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "保存文件")
    @PostMapping("technicManual.saveFiles")
    public TechnicManualDto saveFiles(@Parameter(description = "工艺书ID") @RequestParam Long id,
                                      @RequestBody List<Long> fileIds) {
        var technicManual = technicManualService.saveFiles(id, fileIds);
        return technicManualConverter.toDto(technicManual);
    }


}
