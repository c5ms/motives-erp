package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionContractConverter;
import com.motiveschina.erp.application.converter.ProductionContractItemConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.ProductionContractService;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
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
import java.util.stream.Collectors;

@RestController
@Tag(name = "加工合同管理", description = "加工合同的管理接口")
@RequiredArgsConstructor
public class ProductionContractController {

    private final ProductionContractService productionContractService;
    private final ProductionContractConverter productionContractConverter;
    private final ProductionContractItemConverter productionContractItemConverter;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final ProductionContractRepository productionContractRepository;

    @Operation(summary = "保存")
    @PostMapping("productionContract.save")
    public ProductionContractDto save(@Valid @RequestBody ProductionContractDto dto) {
        var contract = productionContractService.save(dto);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("productionContract.getById")
    public Optional<ProductionContractDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionContractRepository.findById(id).map(productionContractConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("productionContract.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        productionContractService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionContract.query")
    public PageResult<ProductionContractDto> query(@ParameterObject ProductionContractQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionContractService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionContractConverter::toDto);
    }

    @Operation(summary = "提交")
    @PostMapping("productionContract.submit")
    public ProductionContractDto submit(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        var contract = productionContractService.submit(id);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "撤销")
    @PostMapping("productionContract.revoke")
    public ProductionContractDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var contract = productionContractService.revoke(id);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "查询可做合同的排产")
    @GetMapping("productionContract.queryAvailableSchedules")
    public List<ProductionScheduleDto> queryAvailableSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var result = productionContractService.queryAvailableSchedules(contractId);
        return result.stream()
            .map(productionScheduleConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从排产添加合同项")
    @PostMapping("productionContract.addItemsFromSchedules")
    public ProductionContractDto addItemsFromSchedules(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                       @RequestBody List<Long> scheduleIds) {
        var contract = productionContractService.addItemsFromSchedules(contractId, scheduleIds);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "删除合同项")
    @PostMapping("productionContract.removeItem")
    public ProductionContractDto removeItem(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                            @Parameter(description = "合同项ID") @RequestParam Long itemId) {
        var contract = productionContractService.removeItem(contractId, itemId);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "重新生成合同文件")
    @PostMapping("productionContract.regenerateContract")
    public ProductionContractDto regenerateContract(@Parameter(description = "合同ID") @RequestParam Long contractId) throws Exception {
        var contract = productionContractService.regenerateContract(contractId);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "批量更新合同项")
    @PostMapping("productionContract.updateItems")
    public ProductionContractDto updateItems(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                             @Valid @RequestBody List<ProductionContractItemDto> itemDtos) {
        var contract = productionContractService.updateItems(contractId, itemDtos);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "保存附加费用")
    @PostMapping("productionContract.saveItemFee")
    public ProductionContractItemFeeDto saveItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                                                    @Valid @RequestBody ProductionContractItemFeeDto dto) {
        var fee = productionContractService.saveItemFee(contractId, dto);
        return productionContractItemConverter.toDto(fee);
    }

    @Operation(summary = "删除附加费用")
    @PostMapping("productionContract.deleteItemFee")
    public void deleteItemFee(@Parameter(description = "合同ID") @RequestParam Long contractId,
                              @Parameter(description = "合同项ID") @RequestParam Long itemId,
                              @Parameter(description = "费用ID") @RequestParam Long feeId) {
        productionContractService.deleteItemFee(contractId, itemId, feeId);
    }

    @Operation(summary = "查询附加费用列表")
    @GetMapping("productionContract.listItemFees")
    public List<ProductionContractItemFeeDto> listItemFees(@Parameter(description = "合同ID") @RequestParam Long contractId) {
        var fees = productionContractService.listItemFees(contractId);
        return fees.stream().map(productionContractItemConverter::toDto).collect(Collectors.toList());
    }
}
