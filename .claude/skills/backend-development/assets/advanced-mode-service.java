// 高级模式：Service 模板（主从聚合 + Manager）
// 参考：MaterialPurchaseContractService.java
package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialPurchaseContractConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.service.manager.DevelopManager;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import com.motiveschina.erp.framework.AssertionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MaterialPurchaseContractService {
    
    private final MaterialPurchaseContractRepository repository;
    private final MaterialPurchaseContractConverter converter;
    private final DevelopManager developManager;
    
    public MaterialPurchaseContractService(
        MaterialPurchaseContractRepository repository,
        MaterialPurchaseContractConverter converter,
        DevelopManager developManager
    ) {
        this.repository = repository;
        this.converter = converter;
        this.developManager = developManager;
    }
    
    // ========== 写方法优先 ==========
    
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto save(MaterialPurchaseContractDto dto) {
        // 1. 加载或新建
        MaterialPurchaseContract contract = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(MaterialPurchaseContract::new);
        
        // 2. 设值
        contract.setSupplierId(dto.getSupplierId());
        contract.setCurrency(dto.getCurrency());
        
        // 3. 处理子项
        if (dto.getItems() != null) {
            for (var itemDto : dto.getItems()) {
                var item = contract.findItem(itemDto.getId());
                if (item == null) {
                    item = new MaterialPurchaseContractItem();
                }
                item.setMaterialId(itemDto.getMaterialId());
                item.setQuantity(itemDto.getQuantity());
                item.setPrice(itemDto.getPrice());
                contract.addItem(item);
            }
        }
        
        // 4. 整理并保存
        contract.tidy();
        return converter.toDto(repository.save(contract));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MaterialPurchaseContract contract = repository.require(id);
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
    
    // ========== 读方法其次 ==========
    
    @Transactional(readOnly = true)
    public MaterialPurchaseContractDto getById(Long id) {
        return repository.findById(id)
            .map(converter::toDto)
            .orElse(null);
    }
    
    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> query(Pageable pageable) {
        return repository.findAll(pageable)
            .map(converter::toQueryResult);
    }
}
