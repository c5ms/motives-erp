package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialDevOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialDevDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialDevRequirementDto;
import com.motiveschina.erp.application.model.query.MaterialDevOrderQuery;
import com.motiveschina.erp.application.service.MaterialDevOrderService;
import com.motiveschina.erp.domain.core.no.OrderNo;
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
@Tag(name = "物料开发单", description = "物料开发单的增删改查与状态流转")
@RequiredArgsConstructor
public class MaterialDevOrderController {

    private final MaterialDevOrderService materialDevOrderService;

    @Operation(summary = "保存")
    @PostMapping("materialDevOrder.save")
    public MaterialDevOrderDto save(@Validated @RequestBody MaterialDevOrderDto dto) {
        return materialDevOrderService.save(dto);
    }

    @Operation(summary = "从BOM创建物料开发单")
    @PostMapping("materialDevOrder.createFromBom")
    public MaterialDevOrderDto createFromBom(@Parameter(description = "打样单ID") @RequestParam Long sampleOrderId,
                                             @Parameter(description = "BOM ID") @RequestParam Long sampleBomId,
                                             @Validated @RequestBody MaterialDevOrderDto dto) {
        return materialDevOrderService.createFromBom(sampleOrderId, sampleBomId, dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialDevOrder.getById")
    public Optional<MaterialDevOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevOrderService.getById(id);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialDevOrder.getByNo")
    public Optional<MaterialDevOrderDto> getByNo(@Parameter(description = "开发单号") @RequestParam OrderNo no) {
        return materialDevOrderService.getByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialDevOrder.query")
    public PageResult<MaterialDevOrderDto> query(@ParameterObject MaterialDevOrderQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialDevOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("materialDevOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialDevOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("materialDevOrder.submit")
    public MaterialDevOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevOrderService.submit(id);
    }

    @Operation(summary = "开始办理")
    @PostMapping("materialDevOrder.start")
    public MaterialDevOrderDto start(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevOrderService.start(id);
    }

    @Operation(summary = "完成办理")
    @PostMapping("materialDevOrder.complete")
    public MaterialDevOrderDto complete(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevOrderService.complete(id);
    }

    @Operation(summary = "撤回")
    @PostMapping("materialDevOrder.withdraw")
    public MaterialDevOrderDto withdraw(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevOrderService.withdraw(id);
    }

    @Operation(summary = "保存开发需求")
    @PostMapping("materialDevOrder.saveRequirements")
    public List<MaterialDevRequirementDto> saveRequirements(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @Validated @RequestBody List<MaterialDevRequirementDto> requirementDtos) {
        return materialDevOrderService.saveRequirements(orderId, requirementDtos);
    }

    @Operation(summary = "删除开发需求")
    @PostMapping("materialDevOrder.deleteRequirements")
    public void deleteRequirements(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @RequestBody List<Long> requirementIds) {
        materialDevOrderService.deleteRequirements(orderId, requirementIds);
    }

    @Operation(summary = "保存调放样明细")
    @PostMapping("materialDevOrder.saveDetails")
    public List<MaterialDevDetailDto> saveDetails(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @Validated @RequestBody List<MaterialDevDetailDto> detailDtos) {
        return materialDevOrderService.saveDetails(orderId, detailDtos);
    }

    @Operation(summary = "删除调放样明细")
    @PostMapping("materialDevOrder.deleteDetails")
    public void deleteDetails(
        @Parameter(description = "开发单ID") @RequestParam Long orderId,
        @RequestBody List<Long> detailIds) {
        materialDevOrderService.deleteDetails(orderId, detailIds);
    }
}
