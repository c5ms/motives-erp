package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.MaterialInvoiceCounterpartRegisterCommand;
import com.motiveschina.erp.application.model.dto.AvailableShipmentDto;
import com.motiveschina.erp.application.model.dto.MaterialInvoiceCounterpartRegisterDto;
import com.motiveschina.erp.application.model.query.AvailableShipmentQuery;
import com.motiveschina.erp.application.model.query.MaterialInvoiceCounterpartRegisterQuery;
import com.motiveschina.erp.application.service.MaterialInvoiceCounterpartRegisterService;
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
@Tag(name = "物料发票对开登记单管理")
@RequiredArgsConstructor
public class MaterialInvoiceCounterpartRegisterController {

    private final MaterialInvoiceCounterpartRegisterService service;

    @Operation(summary = "保存")
    @PostMapping("materialInvoiceCounterpartRegister.save")
    public MaterialInvoiceCounterpartRegisterDto save(@Valid @RequestBody MaterialInvoiceCounterpartRegisterCommand cmd) {
        return service.save(cmd);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialInvoiceCounterpartRegister.getById")
    public Optional<MaterialInvoiceCounterpartRegisterDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialInvoiceCounterpartRegister.query")
    public PageResult<MaterialInvoiceCounterpartRegisterDto> query(
        @ParameterObject MaterialInvoiceCounterpartRegisterQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "提交")
    @PostMapping("materialInvoiceCounterpartRegister.submit")
    public MaterialInvoiceCounterpartRegisterDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialInvoiceCounterpartRegister.revoke")
    public MaterialInvoiceCounterpartRegisterDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialInvoiceCounterpartRegister.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "校验")
    @PostMapping("materialInvoiceCounterpartRegister.validate")
    public MaterialInvoiceCounterpartRegisterDto validate(@Parameter(description = "ID") @RequestParam Long id) {
        return service.validate(id);
    }

    @Operation(summary = "查询可用走货数据")
    @GetMapping("materialInvoiceCounterpartRegister.listAvailableShipments")
    public List<AvailableShipmentDto> listAvailableShipments(@ParameterObject AvailableShipmentQuery query) {
        return service.listAvailableShipments(query);
    }

    @Operation(summary = "保存关联走货数据")
    @PostMapping("materialInvoiceCounterpartRegister.saveBulkShipmentIds")
    public MaterialInvoiceCounterpartRegisterDto saveBulkShipmentIds(
        @Parameter(description = "登记单ID") @RequestParam Long id,
        @RequestBody List<Long> bulkShipmentIds) {
        return service.saveBulkShipmentIds(id, bulkShipmentIds);
    }

    @Operation(summary = "保存成衣发票")
    @PostMapping("materialInvoiceCounterpartRegister.saveGarmentInvoiceIds")
    public MaterialInvoiceCounterpartRegisterDto saveGarmentInvoiceIds(
        @Parameter(description = "登记单ID") @RequestParam Long id,
        @RequestBody List<Long> garmentInvoiceIds) {
        return service.saveGarmentInvoiceIds(id, garmentInvoiceIds);
    }
}