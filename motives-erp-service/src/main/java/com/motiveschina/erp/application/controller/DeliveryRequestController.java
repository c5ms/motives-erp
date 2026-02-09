package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.DeliveryOrderConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.model.dto.DeliveryOrderDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.application.service.DeliveryOrderService;
import com.motiveschina.erp.application.service.DeliveryRequestService;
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
@Tag(name = "出运受理", description = "出运申请查询与受理接口")
@RequiredArgsConstructor
public class DeliveryRequestController {

    private final DeliveryRequestService deliveryRequestService;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final DeliveryOrderService deliveryOrderService;
    private final DeliveryOrderConverter deliveryOrderConverter;

    @Operation(summary = "根据ID获取出运申请")
    @GetMapping("deliveryRequest.getById")
    public Optional<DeliveryRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryRequestConverter.toDto(id);
    }

    @Operation(summary = "分页查询出运申请")
    @GetMapping("deliveryRequest.query")
    public PageResult<DeliveryRequestDto> query(@ParameterObject DeliveryRequestQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = deliveryRequestService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(deliveryRequestConverter::toDto);
    }

    @Operation(summary = "统一受理：所选申请须均为待受理、同一客户、同一运输方式，新建货运单并加入")
    @PostMapping("deliveryRequest.acceptBatch")
    public DeliveryOrderDto acceptBatch(@RequestBody List<Long> deliveryRequestIds) {
        var order = deliveryOrderService.acceptDeliveryRequests(deliveryRequestIds);
        return deliveryOrderConverter.toDto(order);
    }
}
