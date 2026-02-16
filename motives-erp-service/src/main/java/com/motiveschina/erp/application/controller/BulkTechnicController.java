package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.BulkTechnicConverter;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.query.BulkTechnicQuery;
import com.motiveschina.erp.application.service.BulkTechnicService;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicRepository;
import com.motiveschina.erp.domain.shared.no.OrderNo;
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
@Tag(name = "工艺管理", description = "大货工艺书的管理接口")
@RequiredArgsConstructor
public class BulkTechnicController {

    private final BulkTechnicService bulkTechnicService;
    private final BulkTechnicConverter bulkTechnicConverter;
    private final BulkTechnicRepository bulkTechnicRepository;
    private final BulkOrderConverter bulkOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("technicManual.save")
    public BulkTechnicDto save(@Validated @RequestBody BulkTechnicDto dto) {
        var bulkTechnic = bulkTechnicService.save(dto);
        return bulkTechnicConverter.toDto(bulkTechnic);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("technicManual.getById")
    public Optional<BulkTechnicDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkTechnicRepository.findById(id).map(bulkTechnicConverter::toDto);
    }

    @Operation(summary = "根据编号获取")
    @GetMapping("technicManual.getByNo")
    public Optional<BulkTechnicDto> getByNo(@Parameter(description = "编号") @RequestParam OrderNo no) {
        return bulkTechnicRepository.findByNo(no).map(bulkTechnicConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("technicManual.query")
    public PageResult<BulkTechnicDto> query(@ParameterObject BulkTechnicQuery query,
                                           @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkTechnicService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(bulkTechnicConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("technicManual.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkTechnicService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("technicManual.submit")
    public BulkTechnicDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var bulkTechnic = bulkTechnicService.submit(id);
        return bulkTechnicConverter.toDto(bulkTechnic);
    }

    @Operation(summary = "添加订单")
    @PostMapping("technicManual.addOrders")
    public BulkTechnicDto addOrders(@Parameter(description = "大货工艺书ID") @RequestParam("technicManualId") Long bulkTechnicId,
                                    @RequestBody List<Long> orderIds) {
        var bulkTechnic = bulkTechnicService.addOrders(bulkTechnicId, orderIds);
        return bulkTechnicConverter.toDto(bulkTechnic);
    }

    @Operation(summary = "移除订单")
    @PostMapping("technicManual.removeOrders")
    public BulkTechnicDto removeOrders(@Parameter(description = "大货工艺书ID") @RequestParam("technicManualId") Long bulkTechnicId,
                                       @RequestBody List<Long> orderIds) {
        var bulkTechnic = bulkTechnicService.removeOrders(bulkTechnicId, orderIds);
        return bulkTechnicConverter.toDto(bulkTechnic);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("technicManual.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "大货工艺书ID") @RequestParam("technicManualId") Long bulkTechnicId) {
        return bulkTechnicService.listAvailableOrders(bulkTechnicId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("technicManual.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(@Parameter(description = "大货工艺书ID") @RequestParam("technicManualId") Long bulkTechnicId) {
        return bulkTechnicService.listBoundOrders(bulkTechnicId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "保存文件")
    @PostMapping("technicManual.saveFiles")
    public BulkTechnicDto saveFiles(@Parameter(description = "大货工艺书ID") @RequestParam Long id,
                                    @RequestBody List<Long> fileIds) {
        var bulkTechnic = bulkTechnicService.saveFiles(id, fileIds);
        return bulkTechnicConverter.toDto(bulkTechnic);
    }


}
