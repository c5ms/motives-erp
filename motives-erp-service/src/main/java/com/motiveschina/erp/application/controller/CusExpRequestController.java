package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.CusExpRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CusExpRequestDto;
import com.motiveschina.erp.application.model.query.CusExpRequestQuery;
import com.motiveschina.erp.application.service.CusExpRequestService;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.customs.export.CusExpRequestRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "出口报关申请", description = "出口报关申请查询、保存、删除接口")
@RequiredArgsConstructor
public class CusExpRequestController {

    private final CusExpRequestService cusExpRequestService;
    private final CusExpRequestConverter cusExpRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final CusExpRequestRepository cusExpRequestRepository;

    @Operation(summary = "根据ID获取出口报关申请")
    @GetMapping("cusExpRequest.getById")
    public Optional<CusExpRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return cusExpRequestRepository.findById(id).map(cusExpRequestConverter::toDto);
    }

    @Operation(summary = "分页查询出口报关申请")
    @GetMapping("cusExpRequest.query")
    public PageResult<CusExpRequestDto> query(@ParameterObject CusExpRequestQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = cusExpRequestService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(cusExpRequestConverter::toDto);
    }

    @Operation(summary = "保存出口报关申请（新建或更新，含货物明细）")
    @PostMapping("cusExpRequest.save")
    public CusExpRequestDto save(@RequestBody CusExpRequestDto dto) {
        var request = cusExpRequestService.save(dto);
        return cusExpRequestConverter.toDto(request);
    }

    @Operation(summary = "删除出口报关申请")
    @PostMapping("cusExpRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        cusExpRequestService.delete(id);
    }

    @Operation(summary = "报关委托下的走货计划列表")
    @GetMapping("cusExpRequest.listBulks")
    public List<BulkShipmentDto> listBulks(@Parameter(description = "报关委托ID") @RequestParam Long requestId) {
        var list = cusExpRequestService.listBulks(requestId);
        return list.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Operation(summary = "可添加的走货计划（草稿且未关联任何报关委托）")
    @GetMapping("cusExpRequest.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "报关委托ID") @RequestParam Long requestId) {
        List<BulkShipment> list = cusExpRequestService.listAvailableBulkShipments(requestId);
        return list.stream().map(bulkShipmentConverter::toDto).toList();
    }

    @Operation(summary = "添加走货计划到报关委托")
    @PostMapping("cusExpRequest.addBulks")
    public CusExpRequestDto addBulks(@Parameter(description = "报关委托ID") @RequestParam Long requestId,
                                    @RequestBody List<Long> bulkShipmentIds) {
        var request = cusExpRequestService.addBulks(requestId, bulkShipmentIds);
        return cusExpRequestConverter.toDto(request);
    }

    @Operation(summary = "从报关委托移除走货计划")
    @PostMapping("cusExpRequest.removeBulk")
    public CusExpRequestDto removeBulk(@Parameter(description = "报关委托ID") @RequestParam Long requestId,
                                       @Parameter(description = "走货计划ID") @RequestParam Long bulkShipmentId) {
        var request = cusExpRequestService.removeBulk(requestId, bulkShipmentId);
        return cusExpRequestConverter.toDto(request);
    }

    @Operation(summary = "提交报关委托（草稿→生效）")
    @PostMapping("cusExpRequest.submit")
    public CusExpRequestDto submit(@Parameter(description = "报关委托ID") @RequestParam Long requestId) {
        var request = cusExpRequestService.submit(requestId);
        return cusExpRequestConverter.toDto(request);
    }

    @Operation(summary = "撤销报关委托（生效→草稿）")
    @PostMapping("cusExpRequest.revoke")
    public CusExpRequestDto revoke(@Parameter(description = "报关委托ID") @RequestParam Long requestId) {
        var request = cusExpRequestService.revoke(requestId);
        return cusExpRequestConverter.toDto(request);
    }
}
