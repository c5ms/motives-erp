package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleGarmentOutboundConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundCompleteCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundConfirmCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentOutboundItemCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentOutboundDto;
import com.motiveschina.erp.application.model.query.SampleGarmentOutboundQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutbound;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundItem;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundItemRepository;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundRepository;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundStatus;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SampleGarmentOutboundService {

    private final SampleGarmentOutboundRepository repository;
    private final SampleGarmentOutboundItemRepository itemRepository;
    private final SampleGarmentOutboundConverter converter;
    private final StockRepository stockRepository;
    private final StockManager stockManager;
    private final WarehouseRepository warehouseRepository;

    @Transactional
    public SampleGarmentOutboundDto save(SampleGarmentOutboundCommand command) {
        // 1. 校验必填字段
        AssertionUtils.must(command.getItems() != null && !command.getItems().isEmpty(), "出库明细不能为空");
        // 规则：每条明细的出库数量必须大于0
        for (SampleGarmentOutboundItemCommand item : command.getItems()) {
            AssertionUtils.must(item.getStockId() != null, "库存ID不能为空");
            AssertionUtils.must(item.getQty() != null && item.getQty() > 0, "出库数量必须大于0");
        }
        
        // 2. 创建或查询出库单据实体
        SampleGarmentOutbound entity;
        if (command.getId() != null) {
            entity = repository.findById(command.getId()).orElseThrow(() -> new IllegalArgumentException("出库单据不存在"));
            // 规则：只有草稿状态可编辑
            AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.DRAFT, "只有草稿状态可编辑");
        } else {
            entity = new SampleGarmentOutbound();
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_OUTBOUND).toString());
            entity.setStatus(SampleGarmentOutboundStatus.DRAFT);
        }
        
        // 3. 更新实体字段
        updateEntity(entity, command);
        
        // 4. 保存出库单据
        return converter.toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<SampleGarmentOutboundDto> query(SampleGarmentOutboundQuery query, Pageable pageable) {
        Specification<SampleGarmentOutbound> spec = buildSpec(query);
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public SampleGarmentOutboundDto getById(Long id) {
        return converter.toDto(repository.findById(id).orElse(null));
    }

    @Transactional
    public void delete(Long id) {
        // 1. 查询出库单据
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("出库单据不存在"));
        
        // 2. 校验状态
        // 规则：只有草稿状态可删除
        AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.DRAFT, "只有草稿状态可删除");
        
        // 3. 删除出库单据（明细会自动删除，因为配置了 orphanRemoval）
        repository.delete(entity);
    }

    @Transactional
    public void submit(Long id) {
        // 1. 查询出库单据
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("出库单据不存在"));
        
        // 2. 校验状态
        // 规则：只有草稿状态可提交
        AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.DRAFT, "只有草稿状态可提交");
        
        // 3. 校验每条明细的可用库存
        Map<Long, Integer> stockQtyMap = entity.getItems().stream()
            .collect(Collectors.groupingBy(
                item -> item.getStock().getId(),
                Collectors.summingInt(SampleGarmentOutboundItem::getQty)
            ));
        
        for (Map.Entry<Long, Integer> entry : stockQtyMap.entrySet()) {
            Stock stock = stockRepository.findById(entry.getKey()).orElseThrow(() -> new IllegalArgumentException("库存不存在"));
            // 规则：可用库存必须大于等于出库数量
            AssertionUtils.must(
                stock.getQuantity().getAvailableQty().compareTo(BigDecimal.valueOf(entry.getValue())) >= 0,
                "库存[" + stock.getId() + "]可用数量不足，需要=" + entry.getValue() + "，可用=" + stock.getQuantity().getAvailableQty()
            );
        }
        
        // 4. 更新状态为已提交
        entity.submit();
        repository.save(entity);
    }

    @Transactional
    public SampleGarmentOutboundDto withdraw(Long id) {
        // 1. 查询出库单据
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("出库单据不存在"));
        
        // 2. 执行撤回
        entity.withdraw();
        
        // 3. 保存并返回
        return converter.toDto(repository.save(entity));
    }

    @Transactional
    public void complete(SampleGarmentOutboundCompleteCommand command) {
        // 1. 查询出库单据
        var entity = repository.findById(command.getId()).orElseThrow(() -> new IllegalArgumentException("出库单据不存在"));
        
        // 2. 校验状态
        // 规则：只有已提交状态可办结
        AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.SUBMITTED, "只有已提交状态可办结");

        // 3. 校验库存充足
        for (SampleGarmentOutboundItem item : entity.getItems()) {
            Stock stock = stockRepository.require(item.getStock().getId());
            BigDecimal outboundQty = BigDecimal.valueOf(item.getQty());
            BigDecimal availableQty = stock.getQuantity().getAvailableQty();
            AssertionUtils.must(availableQty.compareTo(outboundQty) >= 0, 
                "款号" + stock.getStyle().getStyleNo() + "库存不足，可用数量：" + availableQty + "，出库数量：" + outboundQty);
        }

        // 4. 记录出库交易（扣减库存并生成交易记录）
        stockManager.recordSampleGarmentOutbound(entity);

        // 5. 更新状态为已执行
        entity.complete(command.getTrackingNos(), getCurrentUserId());
        repository.save(entity);
    }
    
    @Transactional
    public void confirm(SampleGarmentOutboundConfirmCommand command) {
        // 1. 查询出库单据
        var entity = repository.findById(command.getId()).orElseThrow(() -> new IllegalArgumentException("出库单据不存在"));
        
        // 2. 校验状态
        // 规则：只有已执行状态可签收
        AssertionUtils.must(entity.getStatus() == SampleGarmentOutboundStatus.EXECUTED, "只有已执行状态可签收");
        
        // 3. 更新状态为已签收
        entity.confirm(command.getConfirmRemark(), getCurrentUserId());
        repository.save(entity);
    }

    private Long getCurrentUserId() {
        return ServiceUtils.getCurrentUser().getId();
    }

    private void updateEntity(SampleGarmentOutbound entity, SampleGarmentOutboundCommand command) {
        entity.setReason(command.getReason());
        
        if (command.getWarehouseId() != null) {
            entity.setWarehouse(warehouseRepository.getReferenceById(command.getWarehouseId()));
        }
        
        // 处理明细列表
        if (command.getItems() != null) {
            // 构建现有明细的Map（按ID索引）
            Map<Long, SampleGarmentOutboundItem> existingItemsMap = entity.getItems().stream()
                .filter(item -> item.getId() != null)
                .collect(Collectors.toMap(SampleGarmentOutboundItem::getId, Function.identity()));
            
            List<SampleGarmentOutboundItem> newItems = new ArrayList<>();
            
            for (SampleGarmentOutboundItemCommand itemCommand : command.getItems()) {
                SampleGarmentOutboundItem item;
                if (itemCommand.getId() != null && existingItemsMap.containsKey(itemCommand.getId())) {
                    // 更新现有明细
                    item = existingItemsMap.get(itemCommand.getId());
                } else {
                    // 创建新明细
                    item = new SampleGarmentOutboundItem();
                    item.setOutbound(entity);
                }
                item.setStock(stockRepository.getReferenceById(itemCommand.getStockId()));
                item.setQty(itemCommand.getQty());
                newItems.add(item);
            }
            
            // 清空原明细列表，添加新明细列表（orphanRemoval会自动删除不在newItems中的明细）
            entity.getItems().clear();
            entity.getItems().addAll(newItems);
        }
    }

    private Specification<SampleGarmentOutbound> buildSpec(SampleGarmentOutboundQuery query) {
        return Specifications.query(SampleGarmentOutbound.class)
            .and(StringUtils.isNotBlank(query.getNoKeyword()), (root, q, b) -> b.like(root.get("no"), "%" + query.getNoKeyword() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(query.getStockId() != null, (root, q, b) -> {
                // 规则：查询条件包含库存ID时，通过明细表关联查询
                return b.equal(root.join("items").get("stock").get("id"), query.getStockId());
            })
            .getSpec();
    }
}