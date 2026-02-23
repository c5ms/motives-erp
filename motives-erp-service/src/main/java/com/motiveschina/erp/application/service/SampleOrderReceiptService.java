package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleOrderReceiptConverter;
import com.motiveschina.erp.application.model.dto.SampleOrderReceiptDto;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceiptRepository;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceiptStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SampleOrderReceiptService {

    private final SampleOrderReceiptRepository receiptRepository;
    private final SampleOrderRepository sampleOrderRepository;
    private final InventoryManager inventoryManager;
    private final SampleOrderReceiptConverter sampleOrderReceiptConverter;

    @Transactional(readOnly = true)
    public List<SampleOrderReceiptDto> listByOrderId(Long orderId) {
        return receiptRepository.findBySampleOrderId(orderId).stream()
            .map(sampleOrderReceiptConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderReceiptDto create(Long orderId) {
        var order = sampleOrderRepository.findByIdWithItemsAndCharges(orderId).orElseThrow();
        var receipt = order.createReceipt();
        receipt.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_SAMPLE_RECEIPT));
        receipt.setStatus(SampleOrderReceiptStatus.DRAFT);
        receipt.setReceiptDate(LocalDate.now());
        receipt.setQuantity(0);
        receiptRepository.save(receipt);
        return sampleOrderReceiptConverter.toDto(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderReceiptDto save(SampleOrderReceiptDto dto) {
        var receipt = Optional.ofNullable(dto.getId())
            .map(receiptRepository::require)
            .orElseThrow(() -> BusinessException.of("签收记录不存在"));
        AssertionUtils.must(receipt.getStatus() == SampleOrderReceiptStatus.DRAFT, "只有草稿状态可保存");
        receipt.setReceiptDate(dto.getReceiptDate());
        receipt.setWarehouse(dto.getWarehouse());
        receipt.setRemark(dto.getRemark());
        receipt.setQuantity(dto.getQuantity());
        return sampleOrderReceiptConverter.toDto(receiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderReceiptDto submit(Long id) {
        var receipt = receiptRepository.findById(id).orElseThrow();
        AssertionUtils.must(receipt.getStatus() == SampleOrderReceiptStatus.DRAFT, "只有草稿状态可提交");
        AssertionUtils.must(receipt.getQuantity() != null && receipt.getQuantity() > 0, "请填写有效数量");
        receipt.setStatus(SampleOrderReceiptStatus.EFFECTIVE);
        receiptRepository.save(receipt);

        inventoryManager.confirmSampleReceipt(receipt);

        var order = receipt.getSampleOrder();
        order.tidy();
        sampleOrderRepository.save(order);

        return sampleOrderReceiptConverter.toDto(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleOrderReceiptDto revoke(Long id) {
        var receipt = receiptRepository.findById(id).orElseThrow();
        AssertionUtils.must(receipt.getStatus() == SampleOrderReceiptStatus.EFFECTIVE, "只有已生效状态可撤销");
        receipt.setStatus(SampleOrderReceiptStatus.DRAFT);
        inventoryManager.cancelSampleReceipt(receipt);
        return sampleOrderReceiptConverter.toDto(receiptRepository.save(receipt));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = receiptRepository.require(id);
        AssertionUtils.must(receipt.getStatus() == SampleOrderReceiptStatus.DRAFT, "只有草稿状态可删除");
        receiptRepository.delete(receipt);
    }
}
