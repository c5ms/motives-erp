package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryMaterialRemainConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.UpdateFactoryMaterialRemainMaterialActualCommand;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialRemainQuery;
import com.motiveschina.erp.application.service.FactoryMaterialRemainService;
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
@Tag(name = "生产核料单管理", description = "生产核料单的管理接口")
@RequiredArgsConstructor
public class FactoryMaterialRemainderController {

    private final FactoryMaterialRemainService factoryMaterialRemainService;
    private final FactoryMaterialRemainConverter factoryMaterialRemainConverter;
    private final ProductionScheduleConverter productionScheduleConverter;

    @Operation(summary = "根据ID获取核料单详情")
    @GetMapping("factoryMaterialRemain.getById")
    public Optional<FactoryMaterialRemainDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return factoryMaterialRemainConverter.toDto(id);
    }

    @Operation(summary = "分页查询核料单")
    @GetMapping("factoryMaterialRemain.query")
    public PageResult<FactoryMaterialRemainDto> query(@ParameterObject FactoryMaterialRemainQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = factoryMaterialRemainService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(factoryMaterialRemainConverter::toDto);
    }

    @Operation(summary = "批量更新物料实际库存（物料汇总录入，按inventoryId顺序分摊）")
    @PostMapping("factoryMaterialRemain.batchUpdateMaterialActual")
    public FactoryMaterialRemainDto batchUpdateMaterialActual(@Parameter(description = "核料单ID") @RequestParam Long remainId,
                                                              @Valid @RequestBody List<UpdateFactoryMaterialRemainMaterialActualCommand> commands) {
        var remain = factoryMaterialRemainService.batchUpdateMaterialActual(remainId, commands);
        return factoryMaterialRemainConverter.toDto(remain);
    }

    @Operation(summary = "提交核料单（变更库存并锁定排产）")
    @PostMapping("factoryMaterialRemain.submit")
    public FactoryMaterialRemainDto submit(@Parameter(description = "核料单ID") @RequestParam Long remainId) {
        var remain = factoryMaterialRemainService.submit(remainId);
        return factoryMaterialRemainConverter.toDto(remain);
    }

    @Operation(summary = "撤销核料单（退回库存并解锁排产）")
    @PostMapping("factoryMaterialRemain.revoke")
    public FactoryMaterialRemainDto revoke(@Parameter(description = "核料单ID") @RequestParam Long remainId) {
        var remain = factoryMaterialRemainService.revoke(remainId);
        return factoryMaterialRemainConverter.toDto(remain);
    }

    @Operation(summary = "删除核料单（仅待处理/已撤销可删）")
    @PostMapping("factoryMaterialRemain.delete")
    public void delete(@Parameter(description = "核料单ID") @RequestParam Long id) {
        factoryMaterialRemainService.delete(id);
    }
}
