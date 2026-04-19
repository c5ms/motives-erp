package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.ProductionContractUpdateClauseCommand;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.query.ProductionContractQuery;
import com.motiveschina.erp.application.service.ProductionContractService;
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
@Tag(name = "加工合同管理", description = "加工合同的管理接口")
@RequiredArgsConstructor
public class ProductionContractController {

    private final ProductionContractService productionContractService;

    @Operation(summary = "保存条款")
    @PostMapping("productionContract.saveClause")
    public ProductionContractDto saveClause(@Parameter(description = "合同 ID") @RequestParam Long contractId,
                                            @Valid @RequestBody ProductionContractUpdateClauseCommand command) throws Exception {
        return productionContractService.saveClause(contractId, command);
    }

    @Operation(summary = "保存")
    @PostMapping("productionContract.save")
    public ProductionContractDto save(@Valid @RequestBody ProductionContractDto dto) {
        return productionContractService.save(dto);
    }

    @Operation(summary = "根据 ID 获取")
    @GetMapping("productionContract.getById")
    public Optional<ProductionContractDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionContractService.getById(id);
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
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "快速搜索")
    @GetMapping("productionContract.search")
    public PageResult<ProductionContractDto> search(@ParameterObject String keyword,
                                                    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionContractService.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "提交审批")
    @PostMapping("productionContract.submit")
    public ProductionContractDto submit(@Parameter(description = "ID") @RequestParam Long id) throws Exception {
        return productionContractService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("productionContract.revoke")
    public ProductionContractDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return productionContractService.revoke(id);
    }

    @Operation(summary = "查询可做合同的排产")
    @GetMapping("productionContract.queryAvailableSchedules")
    public List<ProductionScheduleDto> queryAvailableSchedules(@Parameter(description = "合同 ID") @RequestParam Long contractId) {
        return productionContractService.queryAvailableSchedules(contractId);
    }

    @Operation(summary = "查询合同已绑定的排产计划")
    @GetMapping("productionContract.listSchedules")
    public List<ProductionScheduleDto> listSchedules(@Parameter(description = "合同 ID") @RequestParam Long contractId) {
        return productionContractService.listSchedules(contractId);
    }

    @Operation(summary = "从排产添加合同项")
    @PostMapping("productionContract.addItemsFromSchedules")
    public ProductionContractDto addItemsFromSchedules(@Parameter(description = "合同 ID") @RequestParam Long contractId,
                                                       @RequestBody List<Long> scheduleIds) {
        return productionContractService.addItemsFromSchedules(contractId, scheduleIds);
    }

    @Operation(summary = "删除合同项")
    @PostMapping("productionContract.removeItem")
    public ProductionContractDto removeItem(@Parameter(description = "合同 ID") @RequestParam Long contractId,
                                            @Parameter(description = "合同项 ID") @RequestParam Long itemId) {
        return productionContractService.removeItem(contractId, itemId);
    }

    @Operation(summary = "重新生成合同文件")
    @PostMapping("productionContract.regenerateContract")
    public ProductionContractDto regenerateContract(@Parameter(description = "合同 ID") @RequestParam Long contractId) throws Exception {
        return productionContractService.regenerateContract(contractId);
    }

    @Operation(summary = "批量更新合同项")
    @PostMapping("productionContract.updateItems")
    public ProductionContractDto updateItems(@Parameter(description = "合同 ID") @RequestParam Long contractId,
                                              @Valid @RequestBody List<ProductionScheduleDto> itemDtos) {
        return productionContractService.updateItems(contractId, itemDtos);
    }

    @Operation(summary = "查询排产的附加费用")
    @GetMapping("productionContract.listScheduleFees")
    public List<ProductionContractFeeDto> listScheduleFees(@Parameter(description = "排产 ID") @RequestParam Long scheduleId) {
        return productionContractService.listScheduleFees(scheduleId);
    }

    @Operation(summary = "保存排产的附加费用")
    @PostMapping("productionContract.saveScheduleFee")
    public ProductionContractFeeDto saveScheduleFee(@Parameter(description = "排产 ID") @RequestParam Long scheduleId,
                                                     @Valid @RequestBody ProductionContractFeeDto dto) {
        return productionContractService.saveScheduleFee(scheduleId, dto);
    }

    @Operation(summary = "删除排产的附加费用")
    @PostMapping("productionContract.deleteScheduleFee")
    public void deleteScheduleFee(@Parameter(description = "排产 ID") @RequestParam Long scheduleId,
                                  @Parameter(description = "费用 ID") @RequestParam Long feeId) {
        productionContractService.deleteScheduleFee(scheduleId, feeId);
    }
}
