package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.StockConverter;
import com.motiveschina.erp.application.converter.StockTransactionConverter;
import com.motiveschina.erp.application.model.dto.StockDto;
import com.motiveschina.erp.application.model.dto.StockTransactionDto;
import com.motiveschina.erp.application.model.query.StockQuery;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.framework.core.NotFoundException;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionRepository;
import com.motiveschina.erp.domain.inventory.stock.StockType;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockTransactionRepository stockTransactionRepository;
    private final StockConverter stockConverter;
    private final StockTransactionConverter stockTransactionConverter;

    /**
     * 分页查询大货物料库存（stockType = BULK_MATERIAL）
     */
    @Transactional(readOnly = true)
    public Page<StockDto> queryBulkMaterial(StockQuery query, Pageable pageable) {
        var spec = buildBaseSpec(query).and((root, q, b) -> b.equal(root.get("stockType"), StockType.BULK_MATERIAL)).getSpec();
        return stockRepository.findAll(spec, pageable).map(stockConverter::toDto);
    }

    /**
     * 分页查询样衣库存（stockType = SAMPLE_GARMENT）
     */
    @Transactional(readOnly = true)
    public Page<StockDto> querySampleGarment(StockQuery query, Pageable pageable) {
        var spec = buildBaseSpec(query).and((root, q, b) -> b.equal(root.get("stockType"), StockType.SAMPLE_GARMENT)).getSpec();
        return stockRepository.findAll(spec, pageable).map(stockConverter::toDto);
    }

    /**
     * 分页查询成衣库存（stockType = GARMENT）
     */
    @Transactional(readOnly = true)
    public Page<StockDto> queryGarment(StockQuery query, Pageable pageable) {
        var spec = buildBaseSpec(query).and((root, q, b) -> b.equal(root.get("stockType"), StockType.GARMENT)).getSpec();
        return stockRepository.findAll(spec, pageable).map(stockConverter::toDto);
    }

    private Specifications<Stock> buildBaseSpec(StockQuery query) {
        return Specifications.query(Stock.class)
            .and(Objects.nonNull(query.getMaterialId()), (root, q, b) -> b.equal(root.get("material").get("id"), query.getMaterialId()))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> b.equal(root.get("supplier").get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get("factory").get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.equal(root.get("bulkOrder").get("no"), query.getBulkOrderNo().trim()))
            .and(StringUtils.isNotBlank(query.getMaterialCodeKeyword()), (root, q, b) -> b.like(root.get("material").get("code"), "%" + query.getMaterialCodeKeyword().trim() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getLocked()), (root, q, b) -> b.equal(root.get("locked"), query.getLocked()));
    }

    @Transactional(readOnly = true)
    public StockDto getById(Long id) {
        return stockConverter.toDto(stockRepository.findByIdForDetail(id).orElseThrow(NotFoundException::empty));
    }

    @Transactional(readOnly = true)
    public List<StockTransactionDto> listTransactions(Long stockId) {
        return stockTransactionRepository.findByStock_IdOrderByIdAsc(stockId).stream()
            .map(stockTransactionConverter::toDto)
            .toList();
    }
}
