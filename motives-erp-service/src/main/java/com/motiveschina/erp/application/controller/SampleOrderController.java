package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SampleOrderChargeDto;
import com.motiveschina.erp.application.model.dto.SampleOrderDeliveryDto;
import com.motiveschina.erp.application.model.dto.SampleOrderDto;
import com.motiveschina.erp.application.model.dto.SampleOrderItemDto;
import com.motiveschina.erp.application.model.dto.SampleOrderReceiptDto;
import com.motiveschina.erp.application.model.query.SampleOrderQuery;
import com.motiveschina.erp.application.service.SampleOrderDeliveryService;
import com.motiveschina.erp.application.service.SampleOrderReceiptService;
import com.motiveschina.erp.application.service.SampleOrderService;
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
@Tag(name = "打样单管理", description = "打样单管理接口")
@RequiredArgsConstructor
public class SampleOrderController {

    private final SampleOrderService sampleOrderService;
    private final SampleOrderReceiptService sampleOrderReceiptService;
    private final SampleOrderDeliveryService sampleOrderDeliveryService;

    @Operation(summary = "保存")
    @PostMapping("sampleOrder.save")
    public SampleOrderDto save(@Validated @RequestBody SampleOrderDto dto) {
        return sampleOrderService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("sampleOrder.getById")
    public Optional<SampleOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleOrderService.getById(id);
    }

    @Operation(summary = "搜索")
    @GetMapping("sampleOrder.search")
    public PageResult<SampleOrderDto> search(@ParameterObject String keyword) {
        var result = sampleOrderService.search(keyword, Pageable.ofSize(20));
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "分页查询")
    @GetMapping("sampleOrder.query")
    public PageResult<SampleOrderDto> query(@ParameterObject SampleOrderQuery query,
                                            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = sampleOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("sampleOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        sampleOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("sampleOrder.submit")
    public SampleOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleOrderService.submit(id);
    }

    @Operation(summary = "完成")
    @PostMapping("sampleOrder.complete")
    public SampleOrderDto complete(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleOrderService.complete(id);
    }

    @Operation(summary = "保存打样条目")
    @PostMapping("sampleOrder.saveItems")
    public List<SampleOrderItemDto> saveItems(@Parameter(description = "打样单ID") @RequestParam Long orderId,
                                                             @RequestBody List<SampleOrderItemDto> itemDtos) {
        return sampleOrderService.saveItems(orderId, itemDtos);
    }

    @Operation(summary = "删除打样条目")
    @PostMapping("sampleOrder.deleteItems")
    public void deleteItems(@Parameter(description = "打样单ID") @RequestParam Long orderId,
                            @RequestBody List<Long> itemIds) {
        sampleOrderService.deleteItems(orderId, itemIds);
    }

    @Operation(summary = "保存收费明细")
    @PostMapping("sampleOrder.saveCharges")
    public List<SampleOrderChargeDto> saveCharges(@Parameter(description = "打样单ID") @RequestParam Long orderId,
                                                                 @RequestBody List<SampleOrderChargeDto> chargeDtos) {
        return sampleOrderService.saveCharges(orderId, chargeDtos);
    }

    @Operation(summary = "删除收费明细")
    @PostMapping("sampleOrder.deleteCharges")
    public void deleteCharges(@Parameter(description = "打样单ID") @RequestParam Long orderId,
                              @RequestBody List<Long> chargeIds) {
        sampleOrderService.deleteCharges(orderId, chargeIds);
    }

    @Operation(summary = "查询签收记录列表")
    @GetMapping("sampleOrder.listReceipts")
    public List<SampleOrderReceiptDto> listReceipts(@Parameter(description = "打样单ID") @RequestParam Long orderId) {
        return sampleOrderReceiptService.listByOrderId(orderId);
    }

    @Operation(summary = "新增签收记录")
    @PostMapping("sampleOrder.createReceipt")
    public SampleOrderReceiptDto createReceipt(@Parameter(description = "打样单ID") @RequestParam Long orderId) {
        return sampleOrderReceiptService.create(orderId);
    }

    @Operation(summary = "保存签收记录")
    @PostMapping("sampleOrder.saveReceipt")
    public SampleOrderReceiptDto saveReceipt(@Validated @RequestBody SampleOrderReceiptDto dto) {
        return sampleOrderReceiptService.save(dto);
    }

    @Operation(summary = "提交签收")
    @PostMapping("sampleOrder.submitReceipt")
    public SampleOrderReceiptDto submitReceipt(@Parameter(description = "签收记录ID") @RequestParam Long id) {
        return sampleOrderReceiptService.submit(id);
    }

    @Operation(summary = "撤销签收")
    @PostMapping("sampleOrder.revokeReceipt")
    public SampleOrderReceiptDto revokeReceipt(@Parameter(description = "签收记录ID") @RequestParam Long id) {
        return sampleOrderReceiptService.revoke(id);
    }

    @Operation(summary = "删除签收记录")
    @PostMapping("sampleOrder.deleteReceipt")
    public void deleteReceipt(@Parameter(description = "签收记录ID") @RequestParam Long id) {
        sampleOrderReceiptService.delete(id);
    }

    @Operation(summary = "查询交付记录列表")
    @GetMapping("sampleOrder.listDeliveries")
    public List<SampleOrderDeliveryDto> listDeliveries(@Parameter(description = "打样单ID") @RequestParam Long orderId) {
        return sampleOrderDeliveryService.listByOrderId(orderId);
    }

    @Operation(summary = "新增交付记录")
    @PostMapping("sampleOrder.createDelivery")
    public SampleOrderDeliveryDto createDelivery(@Parameter(description = "打样单ID") @RequestParam Long orderId) {
        return sampleOrderDeliveryService.create(orderId);
    }

    @Operation(summary = "保存交付记录")
    @PostMapping("sampleOrder.saveDelivery")
    public SampleOrderDeliveryDto saveDelivery(@Validated @RequestBody SampleOrderDeliveryDto dto) {
        return sampleOrderDeliveryService.save(dto);
    }

    @Operation(summary = "提交交付")
    @PostMapping("sampleOrder.submitDelivery")
    public SampleOrderDeliveryDto submitDelivery(@Parameter(description = "交付记录ID") @RequestParam Long id) {
        return sampleOrderDeliveryService.submit(id);
    }

    @Operation(summary = "撤销交付")
    @PostMapping("sampleOrder.cancelDelivery")
    public SampleOrderDeliveryDto cancelDelivery(@Parameter(description = "交付记录ID") @RequestParam Long id) {
        return sampleOrderDeliveryService.cancel(id);
    }

    @Operation(summary = "删除交付记录")
    @PostMapping("sampleOrder.deleteDelivery")
    public void deleteDelivery(@Parameter(description = "交付记录ID") @RequestParam Long id) {
        sampleOrderDeliveryService.delete(id);
    }
}
