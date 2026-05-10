package com.motiveschina.erp.application.manager;

import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInbound;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInboundItem;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.inventory.transaction.StockTransaction;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionBiz;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionRepository;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SampleGarmentInboundManager {

    private final StockRepository stockRepository;
    private final StockTransactionRepository stockTransactionRepository;

    public void completeInbound(SampleGarmentInbound inbound, List<Long> itemIds, List<String> locationRemarks) {
        AssertionUtils.must(inbound.getStatus() == com.motiveschina.erp.domain.inventory.sample.SampleGarmentInboundStatus.SUBMITTED, 
            "只有已提交状态的入库单可以办结");
        AssertionUtils.must(inbound.getItems() != null && !inbound.getItems().isEmpty(), 
            "入库单必须有明细才能办结");
        AssertionUtils.must(itemIds.size() == locationRemarks.size(), 
            "明细ID和存放位置说明数量不一致");

        for (int i = 0; i < itemIds.size(); i++) {
            Long itemId = itemIds.get(i);
            String locationRemark = locationRemarks.get(i);

            SampleGarmentInboundItem item = inbound.getItems().stream()
                .filter(it -> it.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未找到明细ID: " + itemId));

            item.setLocationRemark(locationRemark);

            Stock stock = Stock.createForSampleGarmentInbound(item);
            stockRepository.save(stock);

            StockTransaction transaction = StockTransaction.in(
                stock,
                StockTransactionBiz.SAMPLE_GARMENT_STOCK_IN,
                BigDecimal.valueOf(item.getQty())
            );
            transaction.setSampleGarmentInbound(inbound);
            transaction.setSampleGarmentInboundItemId(item.getId());
            stockTransactionRepository.save(transaction);
        }

        inbound.complete(ServiceUtils.getCurrentUser().getId());
    }

    public void closeInbound(SampleGarmentInbound inbound) {
        AssertionUtils.must(inbound.getStatus() == com.motiveschina.erp.domain.inventory.sample.SampleGarmentInboundStatus.SUBMITTED, 
            "只有已提交状态的入库单可以关闭");
        inbound.close();
    }
}