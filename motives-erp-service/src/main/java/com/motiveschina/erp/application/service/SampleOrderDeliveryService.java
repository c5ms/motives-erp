package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleOrderDeliveryConverter;
import com.motiveschina.erp.application.model.dto.SampleOrderDeliveryDto;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.domain.develop.delivery.SampleOrderDeliveryRepository;
import com.motiveschina.erp.domain.develop.delivery.SampleOrderDeliveryStatus;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SampleOrderDeliveryService {

    private final SampleOrderDeliveryRepository deliveryRepository;
    private final SampleOrderRepository sampleOrderRepository;
    private final InventoryManager inventoryManager;
    private final SampleOrderDeliveryConverter sampleOrderDeliveryConverter;

    @Transactional(readOnly = true)
    public List<SampleOrderDeliveryDto> listByOrderId(Long orderId) {
        return deliveryRepository.findBySampleOrderId(orderId).stream()
            .map(sampleOrderDeliveryConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDeliveryDto create(Long orderId) {
        var order = sampleOrderRepository.require(orderId);
        var delivery = order.createDelivery();
        delivery.setStatus(SampleOrderDeliveryStatus.DRAFT);
        delivery.setDeliveryDate(LocalDate.now());
        delivery.setExpressNo(null);
        delivery.setQuantity(0);
        return sampleOrderDeliveryConverter.toDto(deliveryRepository.save(delivery));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDeliveryDto save(SampleOrderDeliveryDto dto) {
        var delivery = deliveryRepository.require(dto.getId());
        AssertionUtils.must(delivery.getStatus() == SampleOrderDeliveryStatus.DRAFT, "只有草稿状态可保存");
        delivery.setDeliveryDate(dto.getDeliveryDate());
        delivery.setExpressNo(dto.getExpressNo());
        delivery.setRemark(dto.getRemark());
        delivery.setQuantity(dto.getQuantity());
        return sampleOrderDeliveryConverter.toDto(deliveryRepository.save(delivery));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDeliveryDto submit(Long id) {
        var delivery = deliveryRepository.require(id);
        AssertionUtils.must(delivery.getStatus() == SampleOrderDeliveryStatus.DRAFT, "只有草稿状态可提交");
        AssertionUtils.must(delivery.getQuantity() != null && delivery.getQuantity() > 0, "请填写有效数量");
        delivery.deliver();
        inventoryManager.confirmSampleDelivery(delivery);
        var order = delivery.getSampleOrder();
        order.tidy();
        sampleOrderRepository.save(order);
        return sampleOrderDeliveryConverter.toDto(deliveryRepository.save(delivery));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderDeliveryDto cancel(Long id) {
        var delivery = deliveryRepository.require(id);
        AssertionUtils.must(delivery.getStatus() == SampleOrderDeliveryStatus.DELIVERED, "只有已交付状态可撤销");
        delivery.setStatus(SampleOrderDeliveryStatus.DRAFT);
        inventoryManager.cancelSampleDelivery(delivery);
        return sampleOrderDeliveryConverter.toDto(deliveryRepository.save(delivery));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var delivery = deliveryRepository.require(id);
        AssertionUtils.must(delivery.getStatus() == SampleOrderDeliveryStatus.DRAFT, "只有草稿状态可删除");
        deliveryRepository.delete(delivery);
    }

}
