// 高级模式：Service 模板（主从聚合 + Manager）
// 参考：MaterialPurchaseContractService.java
package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseContractConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractItemDto;
import com.motiveschina.erp.application.service.manager.DevelopManager;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractItem;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractItemRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.framework.AssertionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {
    
    private final MaterialPurchaseContractRepository repository;
    private final MaterialPurchaseContractItemRepository itemRepository;
    private final MaterialPurchaseContractConverter converter;
    private final DevelopManager developManager;
    
    // ========== 主表写方法 ==========
    
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto save(MaterialPurchaseContractDto dto) {
        // 1. 加载或新建
        MaterialPurchaseContract contract = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(MaterialPurchaseContract::new);
        
        // 2. 设值（只处理主表字段）
        contract.setSupplierId(dto.getSupplierId());
        contract.setCurrency(dto.getCurrency());
        contract.setRemark(dto.getRemark());
        
        // 3. 新建时初始化
        if (contract.isNew()) {
            contract.setStatus(MaterialPurchaseContractStatus.DRAFT);
        }
        
        // 4. 整理并保存
        contract.tidy();
        return converter.toDto(repository.save(contract));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MaterialPurchaseContract contract = repository.require(id);
        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT, "只有草稿可删除");
        repository.delete(contract);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long id) {
        MaterialPurchaseContract contract = repository.require(id);
        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT, "只有草稿可提交");
        
        // 跨聚合逻辑：通过 Manager
        developManager.submit(contract);
        
        contract.setStatus(MaterialPurchaseContractStatus.SUBMITTED);
        repository.save(contract);
    }
    
    // ========== 子项写方法（单独操作） ==========
    
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractItemDto saveItem(Long contractId, MaterialPurchaseContractItemDto dto) {
        MaterialPurchaseContract contract = repository.require(contractId);
        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT, "只有草稿可编辑明细");
        
        // 1. 加载或新建子项
        MaterialPurchaseContractItem item = Optional.ofNullable(dto.getId())
            .flatMap(contract::findItem)
            .orElseGet(contract::createNewItem);
        
        // 2. 设值
        item.setMaterialId(dto.getMaterialId());
        item.setQuantity(dto.getQuantity());
        item.setPrice(dto.getPrice());
        item.setRemark(dto.getRemark());
        
        // 3. 保存
        itemRepository.save(item);
        repository.save(contract);
        return converter.toItemDto(item);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long contractId, Long itemId) {
        MaterialPurchaseContract contract = repository.require(contractId);
        AssertionUtils.must(contract.getStatus() == MaterialPurchaseContractStatus.DRAFT, "只有草稿可删除明细");
        
        List<MaterialPurchaseContractItem> removed = contract.removeItems(List.of(itemId));
        repository.save(contract);
        itemRepository.deleteAll(removed);
    }
    
    // ========== 读方法 ==========
    
    @Transactional(readOnly = true)
    public MaterialPurchaseContractDto getById(Long id) {
        return repository.findById(id)
            .map(converter::toDto)
            .orElse(null);
    }
    
    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> query(Pageable pageable) {
        return repository.findAll(pageable)
            .map(converter::toDto);
    }
}
