package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.SampleGarmentInboundManager;
import com.motiveschina.erp.application.converter.SampleGarmentInboundConverter;
import com.motiveschina.erp.application.model.command.CompleteItemCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentInboundCommand;
import com.motiveschina.erp.application.model.command.SampleGarmentInboundItemCommand;
import com.motiveschina.erp.application.model.dto.SampleGarmentInboundDto;
import com.motiveschina.erp.application.model.query.SampleGarmentInboundQuery;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.inventory.sample.*;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SampleGarmentInboundService {

    private final SampleGarmentInboundRepository repository;
    private final SampleGarmentInboundConverter converter;
    private final SampleGarmentInboundManager manager;
    private final StyleRepository styleRepository;
    private final CustomerRepository customerRepository;
    private final WarehouseRepository warehouseRepository;

    @Transactional
    public SampleGarmentInboundDto save(SampleGarmentInboundCommand command) {
        // 1. 校验命令参数
        validateCommand(command);

        // 2. 创建或查询入库单实体
        SampleGarmentInbound entity;
        if (command.getId() != null) {
            entity = repository.findById(command.getId()).orElseThrow(() -> new IllegalArgumentException("入库单不存在"));
            AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.DRAFT, "只有草稿状态可编辑");
        } else {
            entity = new SampleGarmentInbound();
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_GARMENT_INBOUND).toString());
            entity.setStatus(SampleGarmentInboundStatus.DRAFT);
        }

        // 3. 更新入库单主表字段
        entity.setReason(command.getReason());
        if (command.getWarehouseId() != null) {
            entity.setWarehouse(warehouseRepository.getReferenceById(command.getWarehouseId()));
        } else {
            entity.setWarehouse(null);
        }

        // 4. 更新明细列表
        if (CollectionUtils.isNotEmpty(command.getItems())) {
            entity.getItems().clear();
            for (SampleGarmentInboundItemCommand itemCommand : command.getItems()) {
                SampleGarmentInboundItem item = createItem(itemCommand);
                entity.addItem(item);
            }
        }

        // 5. 保存入库单
        return converter.toDto(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<SampleGarmentInboundDto> query(SampleGarmentInboundQuery query, Pageable pageable) {
        Specification<SampleGarmentInbound> spec = buildSpec(query);
        return repository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public SampleGarmentInboundDto getById(Long id) {
        return converter.toDto(repository.findById(id).orElse(null));
    }

    @Transactional
    public void delete(Long id) {
        // 1. 查询入库单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("入库单不存在"));

        // 2. 校验状态
        // 规则：只有草稿状态可删除
        AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.DRAFT, "只有草稿状态可删除");

        // 3. 删除入库单
        repository.delete(entity);
    }

    @Transactional
    public void submit(Long id) {
        // 1. 查询入库单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("入库单不存在"));

        // 2. 校验状态
        // 规则：只有草稿状态可提交
        AssertionUtils.must(entity.getStatus() == SampleGarmentInboundStatus.DRAFT, "只有草稿状态可提交");

        // 3. 校验明细
        // 规则：必须有至少一条明细
        AssertionUtils.must(CollectionUtils.isNotEmpty(entity.getItems()), "入库单必须有明细才能提交");

        // 4. 更新状态
        entity.submit();
        repository.save(entity);
    }

    @Transactional
    public SampleGarmentInboundDto withdraw(Long id) {
        // 1. 查询入库单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("入库单不存在"));

        // 2. 执行撤回
        entity.withdraw();

        // 3. 保存并返回
        return converter.toDto(repository.save(entity));
    }

    @Transactional
    public void complete(Long id, List<CompleteItemCommand> commands) {
        // 1. 查询入库单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("入库单不存在"));

        // 2. 预加载明细关联数据
        for (SampleGarmentInboundItem item : entity.getItems()) {
            if (item.getCustomer() != null) {
                Hibernate.initialize(item.getCustomer());
            }
        }

        // 3. 提取明细ID和存放位置说明
        List<Long> itemIds = commands.stream().map(CompleteItemCommand::getItemId).collect(Collectors.toList());
        List<String> locationRemarks = commands.stream().map(CompleteItemCommand::getLocationRemark).collect(Collectors.toList());

        // 4. 调用 Manager 执行办结逻辑
        manager.completeInbound(entity, itemIds, locationRemarks);

        // 5. 保存入库单
        repository.save(entity);
    }

    @Transactional
    public void close(Long id) {
        // 1. 查询入库单
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("入库单不存在"));

        // 2. 调用 Manager 执行关闭逻辑
        manager.closeInbound(entity);

        // 3. 保存入库单
        repository.save(entity);
    }

    private SampleGarmentInboundItem createItem(SampleGarmentInboundItemCommand command) {
        SampleGarmentInboundItem item = new SampleGarmentInboundItem();
        item.setStyle(command.getStyleId() != null ? styleRepository.getReferenceById(command.getStyleId()) : null);
        item.setCustomer(command.getCustomerId() != null ? customerRepository.getReferenceById(command.getCustomerId()) : null);
        item.setColor(command.getColor());
        item.setSize(command.getSize());
        item.setQty(command.getQty());
        item.setSampleGarmentType(command.getSampleGarmentType());
        item.setUnitPrice(command.getUnitPrice());
        item.setComposition(command.getComposition());
        return item;
    }

    private Specification<SampleGarmentInbound> buildSpec(SampleGarmentInboundQuery query) {
        return Specifications.query(SampleGarmentInbound.class)
            .and(StringUtils.isNotBlank(query.getNoKeyword()), (root, q, b) -> b.like(root.get("no"), "%" + query.getNoKeyword() + "%"))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
    }

    private void validateCommand(SampleGarmentInboundCommand command) {
        if (CollectionUtils.isNotEmpty(command.getItems())) {
            for (SampleGarmentInboundItemCommand item : command.getItems()) {
                AssertionUtils.must(item.getQty() != null && item.getQty() > 0, "明细数量必须大于0");
            }
        }
    }
}