package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.application.service.DeliveryRequestService;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "出运委托", description = "出运委托查询、创建、保存接口")
@RequiredArgsConstructor
public class DeliveryRequestController {

    private final DeliveryRequestService deliveryRequestService;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final DeliveryRequestRepository deliveryRequestRepository;

    @Operation(summary = "根据ID获取出运委托")
    @GetMapping("deliveryRequest.getById")
    public Optional<DeliveryRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryRequestRepository.findById(id).map(deliveryRequestConverter::toDto);
    }

    @Operation(summary = "分页查询出运委托")
    @GetMapping("deliveryRequest.query")
    public PageResult<DeliveryRequestDto> query(@ParameterObject DeliveryRequestQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = deliveryRequestService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(deliveryRequestConverter::toDto);
    }

    @Operation(summary = "保存出运委托（新建或更新，不含走货计划）")
    @PostMapping("deliveryRequest.save")
    public DeliveryRequestDto save(@RequestBody DeliveryRequestDto dto) {
        var request = deliveryRequestService.save(dto);
        return deliveryRequestConverter.toDto(request);
    }

    @Operation(summary = "添加走货计划到出运委托")
    @PostMapping("deliveryRequest.addBulks")
    public DeliveryRequestDto addBulks(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                      @RequestBody List<Long> bulkShipmentIds) {
        var request = deliveryRequestService.addBulks(requestId, bulkShipmentIds);
        return deliveryRequestConverter.toDto(request);
    }

    @Operation(summary = "从出运委托移除走货计划")
    @PostMapping("deliveryRequest.removeBulk")
    public DeliveryRequestDto removeBulk(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                        @Parameter(description = "走货计划ID") @RequestParam Long bulkShipmentId) {
        var request = deliveryRequestService.removeBulk(requestId, bulkShipmentId);
        return deliveryRequestConverter.toDto(request);
    }

    @Operation(summary = "提交出运委托（草稿→待受理）")
    @PostMapping("deliveryRequest.submit")
    public DeliveryRequestDto submit(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        var request = deliveryRequestService.submit(requestId);
        return deliveryRequestConverter.toDto(request);
    }

    @Operation(summary = "删除出运委托（仅草稿可删）")
    @PostMapping("deliveryRequest.delete")
    public void delete(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        deliveryRequestService.delete(requestId);
    }

    @Operation(summary = "撤销出运委托（待受理→草稿）")
    @PostMapping("deliveryRequest.revoke")
    public DeliveryRequestDto revoke(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        var request = deliveryRequestService.revoke(requestId);
        return deliveryRequestConverter.toDto(request);
    }

    @Operation(summary = "出运委托下的大货列表（走货计划明细）")
    @GetMapping("deliveryRequest.listBulks")
    public List<BulkShipmentDto> listBulks(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        var list = deliveryRequestService.listBulks(requestId);
        return list.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Operation(summary = "可添加的走货计划（与委托同客户、草稿且未加入本委托）")
    @GetMapping("deliveryRequest.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        List<BulkShipment> list = deliveryRequestService.listAvailableBulkShipments(requestId);
        return list.stream().map(bulkShipmentConverter::toDto).toList();
    }
}
