package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleGarmentBorrowConverter;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.SampleGarmentBorrowDto;
import com.motiveschina.erp.application.model.query.SampleGarmentBorrowQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrow;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRepository;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowStatus;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowItem;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowItemRepository;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRecord;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRecordRepository;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowRecordType;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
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
import java.util.List;

@Service
@RequiredArgsConstructor
public class SampleGarmentBorrowService {

    private final SampleGarmentBorrowRepository repository;
    private final SampleGarmentBorrowConverter converter;
    private final SampleGarmentBorrowItemRepository itemRepository;
    private final SampleGarmentBorrowRecordRepository recordRepository;
    private final StockRepository stockRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockManager stockManager;

    @Transactional
    public SampleGarmentBorrowDto save(SampleGarmentBorrowCommand command) {
        // 1. 校验必填字段
        AssertionUtils.must(command.getItems() != null && !command.getItems().isEmpty(), "借样明细不能为空");
        // 规则：每条明细的借出数量必须大于0且为整数
        for (SampleGarmentBorrowItemCommand item : command.getItems()) {
            AssertionUtils.must(item.getStockId() != null, "库存ID不能为空");
            AssertionUtils.must(item.getBorrowQty() != null && item.getBorrowQty() > 0, "借出数量必须大于0");
        }

        // 2. 创建或查询借样单实体
        SampleGarmentBorrow entity;
        if (command.getId() != null) {
            entity = repository.findById(command.getId()).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
            // 规则：只有草稿状态可编辑
            AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.DRAFT, "只有草稿状态可编辑");
        } else {
            entity = new SampleGarmentBorrow();
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_BORROW).toString());
            entity.setStatus(SampleGarmentBorrowStatus.DRAFT);
        }

        // 3. 更新主表字段
        updateEntity(entity, command);

        // 4. 更新明细列表
        entity.getItems().clear();
        for (SampleGarmentBorrowItemCommand itemCommand : command.getItems()) {
            SampleGarmentBorrowItem item = new SampleGarmentBorrowItem();
            item.setStock(stockRepository.getReferenceById(itemCommand.getStockId()));
            item.setBorrowQty(itemCommand.getBorrowQty());
            item.setReturnedQty(0);
            item.setLostQty(0);
            entity.addItem(item);
        }

        // 5. 保存借样单（明细会自动级联保存）
        return converter.toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<SampleGarmentBorrowDto> query(SampleGarmentBorrowQuery query, Pageable pageable) {
        Specification<SampleGarmentBorrow> spec = buildSpec(query);
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public SampleGarmentBorrowDto getById(Long id) {
        return converter.toDto(repository.findById(id).orElse(null));
    }

    @Transactional
    public void delete(Long id) {
        // 1. 查询借样单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有草稿和已提交状态可删除
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.DRAFT 
            || entity.getStatus() == SampleGarmentBorrowStatus.SUBMITTED, "只有草稿和已提交状态可删除");
        
        // 3. 删除借样单
        repository.delete(entity);
    }

    @Transactional
    public void submit(Long id) {
        // 1. 查询借样单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有草稿状态可提交
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.DRAFT, "只有草稿状态可提交");
        
        // 3. 更新状态为已提交(不扣减库存)
        entity.setStatus(SampleGarmentBorrowStatus.SUBMITTED);
        repository.save(entity);
    }

    @Transactional
    public void complete(SampleGarmentBorrowCompleteCommand command) {
        // 1. 查询借样单
        var entity = repository.findById(command.getBorrowId()).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有已提交状态可办结
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.SUBMITTED, "只有已提交状态可办结");
        
        // 3. 查询借样明细
        var items = itemRepository.findByBorrowId(entity.getId());
        
        // 4. 校验库存可用数量充足
        // 规则：办结时校验库存可用数量，且借出数量必须为整数
        for (var item : items) {
            AssertionUtils.must(item.getBorrowQty() != null && item.getBorrowQty() > 0, 
                "借出数量必须大于0: 明细ID=" + item.getId() + ", 借出数量=" + item.getBorrowQty());
            var stock = stockRepository.findById(item.getStock().getId())
                .orElseThrow(() -> new IllegalArgumentException("库存不存在: " + item.getStock().getId()));
            AssertionUtils.must(stock.getQuantity() != null 
                && stock.getQuantity().getAvailableQty().compareTo(BigDecimal.valueOf(item.getBorrowQty())) >= 0, 
                "库存可用数量不足: 库存ID=" + item.getStock().getId() + ", 可用数量=" + stock.getQuantity().getAvailableQty() + ", 借出数量=" + item.getBorrowQty());
        }
        
        // 5. 扣减库存并生成交易记录
        stockManager.recordSampleGarmentBorrowOut(entity);
        
        // 6. 填写每条明细的物流单号
        for (var itemComplete : command.getItems()) {
            var item = items.stream()
                .filter(i -> i.getId().equals(itemComplete.getItemId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("明细不存在: " + itemComplete.getItemId()));
            item.setTrackingNumber(itemComplete.getTrackingNumber());
            itemRepository.save(item);
        }
        
        // 6. 状态流转为已借出
        entity.setStatus(SampleGarmentBorrowStatus.BORROWED);
        repository.save(entity);
    }

@Transactional
    public void confirmReceived(SampleGarmentBorrowReceivedCommand command) {
        // 1. 查询借样单
        var entity = repository.findById(command.getBorrowId()).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有已借出状态可确认签收
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.BORROWED, "只有已借出状态可确认签收");
        
        // 3. 更新状态为已签收并记录签收时间和备注
        entity.setStatus(SampleGarmentBorrowStatus.RECEIVED);
        entity.setReceivedTime(LocalDateTime.now());
        entity.setReceivedRemark(command.getRemark());
        repository.save(entity);
    }

    @Transactional
    public void extendDueDate(Long id, java.time.LocalDate newDueDate) {
        // 1. 查询借样单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有已签收状态可延期
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.RECEIVED, "只有已签收状态可延期");
        
        // 3. 更新归还期限
        entity.setReturnDueDate(newDueDate);
        repository.save(entity);
    }

    @Transactional
    public void giveBack(SampleGarmentBorrowGiveBackCommand command) {
        // 1. 查询借样单
        var entity = repository.findById(command.getBorrowId()).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有已签收状态可归还
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.RECEIVED, "只有已签收状态可归还");
        
        // 3. 校验归还明细
        // 规则：每条归还明细的数量必须大于0，且不能超过该明细的未归还数量
        var itemMap = entity.getItems().stream()
            .collect(java.util.stream.Collectors.toMap(
                SampleGarmentBorrowItem::getId,
                java.util.function.Function.identity()
            ));
        
        List<StockManager.ItemReturnInfo> returnInfos = new java.util.ArrayList<>();
        for (SampleGarmentBorrowGiveBackCommand.ItemGiveBack itemGiveBack : command.getItems()) {
            AssertionUtils.must(itemGiveBack.getReturnQty() != null && itemGiveBack.getReturnQty() > 0, 
                "归还数量必须大于0: 明细ID=" + itemGiveBack.getItemId());
            
            var item = itemMap.get(itemGiveBack.getItemId());
            AssertionUtils.must(item != null, 
                "明细不存在: " + itemGiveBack.getItemId());
            
            Integer itemBorrowQty = item.getBorrowQty() != null ? item.getBorrowQty() : 0;
            Integer itemReturnedQty = item.getReturnedQty() != null ? item.getReturnedQty() : 0;
            Integer itemLostQty = item.getLostQty() != null ? item.getLostQty() : 0;
            Integer itemUnreturned = itemBorrowQty - itemReturnedQty - itemLostQty;
            
            AssertionUtils.must(itemGiveBack.getReturnQty() <= itemUnreturned, 
                "归还数量不能超过该明细未归还数量: 明细ID=" + itemGiveBack.getItemId() 
                + ", 未归还数量=" + itemUnreturned + ", 归还数量=" + itemGiveBack.getReturnQty());
            
            // 4. 更新明细的归还数量
            item.setReturnedQty(itemReturnedQty + itemGiveBack.getReturnQty());
            itemRepository.save(item);
            
            // 5. 创建归还操作记录
            var currentUser = ServiceUtils.getCurrentUser();
            SampleGarmentBorrowRecord record = new SampleGarmentBorrowRecord();
            record.setBorrowId(entity.getId());
            record.setBorrowItemId(item.getId());
            record.setOperationType(SampleGarmentBorrowRecordType.RETURN);
            record.setQty(itemGiveBack.getReturnQty());
            record.setRemark(itemGiveBack.getRemark());
            record.setOperationTime(LocalDateTime.now());
            record.setOperatorId(currentUser.getId());
            record.setOperatorName(currentUser.getName());
            recordRepository.save(record);
            
            // 6. 收集明细归还信息
            returnInfos.add(new StockManager.ItemReturnInfo(item.getId(), itemGiveBack.getReturnQty()));
        }
        
        // 7. 恢复库存并生成交易记录
        stockManager.recordSampleGarmentBorrowReturn(entity, returnInfos);
        
        // 7. 检查完成状态
        checkCompletion(entity);
        repository.save(entity);
    }

    @Transactional
    public void confirmLost(SampleGarmentBorrowLostCommand command) {
        // 1. 查询借样单
        var entity = repository.findById(command.getBorrowId()).orElseThrow(() -> new IllegalArgumentException("借样单不存在"));
        
        // 2. 校验状态
        // 规则：只有已签收状态可确认丢失
        AssertionUtils.must(entity.getStatus() == SampleGarmentBorrowStatus.RECEIVED, "只有已签收状态可确认丢失");
        
        // 3. 校验丢失明细
        // 规则：每条丢失明细的数量必须大于0，且不能超过该明细的剩余归还数量
        var itemMap = entity.getItems().stream()
            .collect(java.util.stream.Collectors.toMap(
                SampleGarmentBorrowItem::getId,
                java.util.function.Function.identity()
            ));
        
        for (SampleGarmentBorrowLostCommand.ItemLost itemLost : command.getItems()) {
            AssertionUtils.must(itemLost.getLostQty() != null && itemLost.getLostQty() > 0, 
                "丢失数量必须大于0: 明细ID=" + itemLost.getItemId());
            
            var item = itemMap.get(itemLost.getItemId());
            AssertionUtils.must(item != null, 
                "明细不存在: " + itemLost.getItemId());
            
            Integer itemBorrowQty = item.getBorrowQty() != null ? item.getBorrowQty() : 0;
            Integer itemReturnedQty = item.getReturnedQty() != null ? item.getReturnedQty() : 0;
            Integer itemLostQty = item.getLostQty() != null ? item.getLostQty() : 0;
            Integer remainingQty = itemBorrowQty - itemReturnedQty - itemLostQty;
            
            AssertionUtils.must(itemLost.getLostQty() <= remainingQty, 
                "丢失数量不能超过该明细剩余归还数量: 明细ID=" + itemLost.getItemId() 
                + ", 剩余归还数量=" + remainingQty + ", 丢失数量=" + itemLost.getLostQty());
            
            // 4. 更新明细的丢失数量
            item.setLostQty(itemLostQty + itemLost.getLostQty());
            itemRepository.save(item);
            
            // 5. 创建丢失操作记录
            var currentUser = ServiceUtils.getCurrentUser();
            SampleGarmentBorrowRecord record = new SampleGarmentBorrowRecord();
            record.setBorrowId(entity.getId());
            record.setBorrowItemId(item.getId());
            record.setOperationType(SampleGarmentBorrowRecordType.LOST);
            record.setQty(itemLost.getLostQty());
            record.setRemark(itemLost.getRemark());
            record.setOperationTime(LocalDateTime.now());
            record.setOperatorId(currentUser.getId());
            record.setOperatorName(currentUser.getName());
            recordRepository.save(record);
        }
        
        // 6. 检查完成状态
        checkCompletion(entity);
        repository.save(entity);
    }

    public List<SampleGarmentBorrowDto> queryByStockId(Long stockId) {
        return repository.findByStockId(stockId).stream().map(converter::toDto).toList();
    }

    private void updateEntity(SampleGarmentBorrow entity, SampleGarmentBorrowCommand command) {
        entity.setBorrower(command.getBorrower());
        entity.setBorrowDate(command.getBorrowDate());
        entity.setBorrowObject(command.getBorrowObject());
        entity.setReturnDueDate(command.getReturnDueDate());
        entity.setReason(command.getReason());
        
        if (command.getWarehouseId() != null) {
            entity.setWarehouse(warehouseRepository.getReferenceById(command.getWarehouseId()));
        }
        
        if (command.getBorrowObject() != null) {
            switch (command.getBorrowObject()) {
                case CUSTOMER:
                    if (command.getCustomerId() != null) {
                        entity.setCustomer(customerRepository.getReferenceById(command.getCustomerId()));
                    }
                    entity.setFactory(null);
                    entity.setSupplier(null);
                    break;
                case FACTORY:
                    if (command.getFactoryId() != null) {
                        entity.setFactory(factoryRepository.getReferenceById(command.getFactoryId()));
                    }
                    entity.setCustomer(null);
                    entity.setSupplier(null);
                    break;
                case SUPPLIER:
                    if (command.getSupplierId() != null) {
                        entity.setSupplier(supplierRepository.getReferenceById(command.getSupplierId()));
                    }
                    entity.setCustomer(null);
                    entity.setFactory(null);
                    break;
            }
        }
    }

    private Specification<SampleGarmentBorrow> buildSpec(SampleGarmentBorrowQuery query) {
        return Specifications.query(SampleGarmentBorrow.class)
            .and(StringUtils.isNotBlank(query.getNoKeyword()), (root, q, b) -> b.like(root.get("no"), "%" + query.getNoKeyword() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getBorrowerKeyword()), (root, q, b) -> b.like(root.get("borrower"), "%" + query.getBorrowerKeyword() + "%"))
            .and(query.getBorrowObject() != null, (root, q, b) -> b.equal(root.get("borrowObject"), query.getBorrowObject()))
            .and(query.getCustomerId() != null, (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(query.getFactoryId() != null, (root, q, b) -> b.equal(root.get("factory").get("id"), query.getFactoryId()))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(query.getBorrowDateFrom() != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get("borrowDate"), query.getBorrowDateFrom()))
            .and(query.getBorrowDateTo() != null, (root, q, b) -> b.lessThanOrEqualTo(root.get("borrowDate"), query.getBorrowDateTo()))
            .and(query.getReturnDueDateFrom() != null, (root, q, b) -> b.greaterThanOrEqualTo(root.get("returnDueDate"), query.getReturnDueDateFrom()))
            .and(query.getReturnDueDateTo() != null, (root, q, b) -> b.lessThanOrEqualTo(root.get("returnDueDate"), query.getReturnDueDateTo()))
            .getSpec();
    }

    private void checkCompletion(SampleGarmentBorrow entity) {
        // 规则：归还数量+丢失数量 >= 借出数量时自动完成
        if (entity.isFinished()) {
            entity.setStatus(SampleGarmentBorrowStatus.FINISHED);
        }
    }
}