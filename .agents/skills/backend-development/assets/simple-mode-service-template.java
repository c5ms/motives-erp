// 简单模式：Service 模板
// 参考：CustomerService.java
package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.CustomerConverter;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.query.CustomerQuery;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.framework.AssertionUtils;
import com.motiveschina.erp.framework.Specifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {
    
    private final CustomerRepository repository;
    private final CustomerConverter converter;
    
    public CustomerService(CustomerRepository repository, CustomerConverter converter) {
        this.repository = repository;
        this.converter = converter;
    }
    
    // ========== 写方法优先 ==========
    
    @Transactional(rollbackFor = Exception.class)
    public CustomerDto save(CustomerDto dto) {
        // 1. 加载或新建
        Customer customer = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(Customer::new);
        
        // 2. 唯一性校验
        List<Customer> existing = repository.findByIdNotEqualAndCode(dto.getId(), dto.getCode());
        AssertionUtils.must(existing.isEmpty(), "客户编码已存在");
        
        // 3. 设值
        customer.setCode(dto.getCode());
        customer.setName(dto.getName());
        customer.setShortName(dto.getShortName());
        // ... 其他字段
        
        // 4. 新建时初始化
        if (customer.isNew()) {
            customer.setNo(generateNo());
            customer.setStatus(PartnerStatus.DRAFT);
        }
        
        // 5. 保存并转换
        repository.save(customer);
        return converter.toDto(customer);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Customer customer = repository.require(id);
        repository.delete(customer);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public CustomerDto submit(Long id) {
        Customer customer = repository.require(id,"无此客户");
        AssertionUtils.must(customer.getStatus() == PartnerStatus.DRAFT, "只有草稿可提交");
        customer.setStatus(PartnerStatus.ENABLED);
        return converter.toDto(repository.save(customer));
    }
    
    // ========== 读方法其次 ==========
    
    @Transactional(readOnly = true)
    public CustomerDto getById(Long id) {
        return repository.findById(id)
            .map(converter::toDto)
            .orElse(null);
    }
    
    @Transactional(readOnly = true)
    public Page<CustomerDto> query(CustomerQuery query, Pageable pageable) {
        var spec = Specifications.query(Customer.class)
            .and("code", query.getCode())
            .and("name", query.getName())
            .and("status", query.getStatus())
            .getSpec();
        
        return repository.findAll(spec, pageable)
            .map(converter::toQueryResult);
    }
    
    private String generateNo() {
        // 生成单号逻辑
        return "CUS" + System.currentTimeMillis();
    }
}
