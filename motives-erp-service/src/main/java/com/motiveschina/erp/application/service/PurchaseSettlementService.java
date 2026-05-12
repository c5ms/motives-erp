package com.motiveschina.erp.application.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.converter.PurchaseSettlementConverter;
import com.motiveschina.erp.application.converter.PurchaseSettlementFeeConverter;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementInvoiceMatchReceiptItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.command.PurchaseSettlementItemSettleCommand;
import com.motiveschina.erp.application.model.query.PurchaseSettlementPickReceiptItemQuery;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.domain.financial.invoice.InvoiceMatchRequestItemRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFee;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFee;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFeeRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderRepository;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseSettlementService {

    private final PurchaseSettlementRepository settlementRepository;
    private final PurchaseOrderRepository contractRepository;
    private final PurchaseOrderFeeRepository contractFeeRepository;
    private final MaterialReceiptRepository receiptRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final PurchaseSettlementConverter converter;
    private final PurchaseSettlementFeeConverter feeConverter;
    private final MaterialReceiptConverter receiptConverter;
    private final MaterialBatchConverter materialBatchConverter;
    private final PurchaseManager purchaseManager;
    private final InvoiceMatchRequestItemRepository invoiceMatchRequestItemRepository;
    private final LedgerManager ledgerManager;
    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto create(Long contractId) {
        var contract = contractRepository.require(contractId);
        var settlement = PurchaseSettlement.create(contract);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_SETTLEMENT));
        settlementRepository.save(settlement);
        return converter.toDtoWithReceipts(settlement, Collections.emptyList(), contract.getFees());
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto save(PurchaseSettlementDto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.setSettlementDate(dto.getSettlementDate());
        settlement.setSettler(dto.getSettler());
        settlement.setRemark(dto.getRemark());
        settlementRepository.save(settlement);

        return getById(dto.getId()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<MaterialReceiptDto> availableReceipts(Long contractId) {
        var receipts = receiptRepository.findAvailableForSettlement(contractId);
        return receipts.stream()
            .map(receiptConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialReceiptDto> listAvailableReceipts(Long contractId) {
        var receipts = receiptRepository.findAvailableForSettlement(contractId);
        return receipts.stream()
            .map(receiptConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialBatchDto> listBoundBatches(Long settlementId) {
        var settlement = settlementRepository.findWithFeesById(settlementId).orElse(null);
        if (settlement == null) {
            return Collections.emptyList();
        }

        var feeMap = settlement.getSettlementFees().stream()
            .filter(f -> f.getMaterialBatch() != null)
            .collect(Collectors.groupingBy(f -> f.getMaterialBatch().getId()));

        var receipts = receiptRepository.findByPurchaseSettlement_Id(settlementId);
        return receipts.stream()
            .sorted(Comparator.comparing(r -> r.getNo() != null ? r.getNo().toString() : ""))
            .flatMap(r -> r.getItems().stream())
            .map(item -> {
                var dto = materialBatchConverter.toDto(item);
                var fees = feeMap.getOrDefault(item.getId(), Collections.emptyList());
                dto.setFees(fees.stream().map(feeConverter::toDto).toList());
                return dto;
            })
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto addReceipts(Long settlementId, List<Long> receiptIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var receipts = receiptRepository.findAllById(receiptIds);
        for (var receipt : receipts) {
            // 规则：只有已生效且已收货的收料单才能结算
            AssertionUtils.must(receipt.getStatus() == MaterialReceiptStatus.EFFECTIVE
                    && receipt.getReceiveStatus() == MaterialReceiptReceiveStatus.RECEIVED,
                "收料单[" + receipt.getNo() + "]状态不是已生效或未完成收货，无法结算");
            AssertionUtils.must(receipt.getPurchaseSettlement() == null,
                "收料单[" + receipt.getNo() + "]已关联其他结算单");
            AssertionUtils.must(receipt.getPurchaseOrder().hasTheSameId(settlement.getPurchaseOrder().getId()),
                "收料单[" + receipt.getNo() + "]合同与结算单不一致");

            receipt.setPurchaseSettlement(settlement);
            for (var item : receipt.getItems()) {
                item.setPurchaseSettlement(settlement);
            }
        }
        receiptRepository.saveAll(receipts);

        var allReceipts = receiptRepository.findByPurchaseSettlement_Id(settlementId);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(allReceipts, contractFees);
        settlementRepository.save(settlement);

        return converter.toDtoWithReceipts(settlement, allReceipts, contractFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto removeReceipt(Long settlementId, Long receiptId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var receipt = receiptRepository.require(receiptId);
        AssertionUtils.must(receipt.getPurchaseSettlement() != null && receipt.getPurchaseSettlement().hasTheSameId(settlementId),
            "收料单未关联该结算单");

        receipt.setPurchaseSettlement(null);
        for (var item : receipt.getItems()) {
            item.setPurchaseSettlement(null);
        }
        receiptRepository.save(receipt);

        var allReceipts = receiptRepository.findByPurchaseSettlement_Id(settlementId);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(allReceipts, contractFees);
        settlementRepository.save(settlement);

        return converter.toDtoWithReceipts(settlement, allReceipts, contractFees);
    }



    @Transactional(readOnly = true)
    public List<PurchaseSettlementInvoiceMatchReceiptItemDto> listInvoiceMatchBatches(Long settlementId) {
        if (settlementId == null) {
            return List.of();
        }
        var matchItems = invoiceMatchRequestItemRepository.findAllByPurchaseSettlementId(settlementId);
        if (matchItems.isEmpty()) {
            return List.of();
        }

        var materialBatchIds = matchItems.stream()
            .map(x -> x.getMaterialBatchId())
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        var materialBatches = materialBatchRepository.findAllByIdInWithSettlementAndReceipt(materialBatchIds);
        var receiptItemById = materialBatches.stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(x -> x.getId(), x -> x, (a, b) -> a));

        return matchItems.stream().map(mi -> {
            var dto = new PurchaseSettlementInvoiceMatchReceiptItemDto();
            dto.setMatchItemId(mi.getId());
            dto.setRequestId(mi.getRequest() != null ? mi.getRequest().getId() : null);
            dto.setRequestNo(mi.getRequest() != null && mi.getRequest().getNo() != null ? mi.getRequest().getNo().toString() : null);
            dto.setInvoiceDetails(mi.getInvoiceDetails() != null
                ? mi.getInvoiceDetails().stream().map(x -> x != null ? x.getInvoiceId() : null).filter(Objects::nonNull).toList()
                : List.of());

            Long rid = mi.getMaterialBatchId();
            dto.setMaterialBatchId(rid);
            var item = rid != null ? receiptItemById.get(rid) : null;
            if (item != null) {
                if (item.getPurchaseSettlement() != null && item.getPurchaseSettlement().getNo() != null) {
                    dto.setSettlementNo(item.getPurchaseSettlement().getNo().toString());
                }
                if (item.getMaterialReceipt() != null && item.getMaterialReceipt().getNo() != null) {
                    dto.setMaterialReceiptNo(item.getMaterialReceipt().getNo().toString());
                }
                if (item.getMaterialReceipt() != null && item.getMaterialReceipt().getPurchaseOrder() != null && item.getMaterialReceipt().getPurchaseOrder().getNo() != null) {
                    dto.setContractNo(item.getMaterialReceipt().getPurchaseOrder().getNo().toString());
                }
                dto.setMaterialBatch(materialBatchConverter.toDto(item));
            }
            return dto;
        }).toList();
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseSettlementDto> getById(Long id) {
        return settlementRepository.findWithContractFeesById(id)
            .map(s -> {
                var receipts = receiptRepository.findByPurchaseSettlement_Id(s.getId());
                var contractFees = s.getPurchaseOrder() != null
                    ? s.getPurchaseOrder().getFees()
                    : Collections.<PurchaseOrderFee>emptyList();
                return converter.toDtoWithReceipts(s, receipts, contractFees);
            });
    }

    @Transactional(readOnly = true)
    public Optional<PurchaseSettlementDto> getByReceiptId(Long receiptId) {
        return settlementRepository.findByReceiptId(receiptId)
            .map(s -> {
                var receipts = receiptRepository.findByPurchaseSettlement_Id(s.getId());
                var contractFees = s.getPurchaseOrder() != null
                    ? s.getPurchaseOrder().getFees()
                    : Collections.<PurchaseOrderFee>emptyList();
                return converter.toDtoWithReceipts(s, receipts, contractFees);
            });
    }

    @Transactional(readOnly = true)
    public Page<PurchaseSettlementDto> query(PurchaseSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(PurchaseSettlement.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(PurchaseSettlement.Fields.no), query.getNo().toString()))
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(PurchaseSettlement.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(PurchaseSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get(PurchaseSettlement.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getContractId()),
                (root, q, b) -> b.equal(root.get(PurchaseSettlement.Fields.purchaseOrder).get("id"), query.getContractId()))
            .and(StrUtil.isNotBlank(query.getContractNo()),
                (root, q, b) -> b.like(root.get(PurchaseSettlement.Fields.purchaseOrder).get("no").as(String.class), "%" + query.getContractNo() + "%"))
            .getSpec();
        return settlementRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto settleItems(PurchaseSettlementItemSettleCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var receipts = receiptRepository.findByPurchaseSettlement_Id(command.getSettlementId());

        for (var itemCmd : command.getItems()) {
            var itemOpt = receipts.stream()
                .flatMap(r -> r.getItems().stream())
                .filter(item -> item.hasTheSameId(itemCmd.getMaterialBatchId()))
                .findFirst();

            itemOpt.ifPresent(item -> {
                var settledQty = itemCmd.getSettledQty() != null ? itemCmd.getSettledQty() : BigDecimal.ZERO;
                var settleUnitPrice = itemCmd.getSettledUnitPrice() != null ? itemCmd.getSettledUnitPrice() : item.getContractUnitPrice();
                var settleRemark = itemCmd.getSettlementRemark();
                var totalFeeAmount = item.getTotalFeeAmount();
                item.settle(settledQty, settleUnitPrice, totalFeeAmount, settleRemark);
            });
        }

        receiptRepository.saveAll(receipts);

        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        purchaseManager.refreshContractReceiptTotals(settlement.getPurchaseOrder());
        return converter.toDtoWithReceipts(settlement, receipts, contractFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto selectContractFees(Long id, List<Long> contractFeeIds) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        if (CollUtil.isNotEmpty(contractFeeIds)) {
            var fees = contractFeeRepository.findAllById(contractFeeIds);
            for (var fee : fees) {
                AssertionUtils.must(!Boolean.TRUE.equals(fee.getIsSettled()), "费用[" + fee.getFeeType() + "]已被其他结算单结算");
            }
            settlement.setContractFeeIds(contractFeeIds);
        } else {
            settlement.setContractFeeIds(new ArrayList<>());
        }

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto addFee(Long id, PurchaseSettlementFeeDto feeDto) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var fee = BeanUtil.copyProperties(feeDto, PurchaseSettlementFee.class);
        settlement.addSettlementFee(fee);

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto updateFee(Long id, PurchaseSettlementFeeDto feeDto) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.getSettlementFees().stream()
            .filter(f -> f.hasTheSameId(feeDto.getId()))
            .findFirst()
            .ifPresent(fee -> {
                fee.setFeeType(feeDto.getFeeType());
                fee.setAmount(feeDto.getAmount());
                fee.setRemark(feeDto.getRemark());
            });

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto removeFee(Long id, Long feeId) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        settlement.removeSettlementFee(feeId);

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto updateItemFees(Long settlementId, Long itemId, List<PurchaseSettlementFeeDto> feeDtos) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var item = materialBatchRepository.require(itemId);
        AssertionUtils.must(item.getPurchaseSettlement() != null && item.getPurchaseSettlement().hasTheSameId(settlementId),
            "收料批次未关联该结算单");

        settlement.removeItemFees(itemId);

        BigDecimal totalFeeAmount = BigDecimal.ZERO;
        for (var dto : feeDtos) {
            var fee = BeanUtil.copyProperties(dto, PurchaseSettlementFee.class);
            fee.setId(null);
            fee.setVersion(null);
            fee.setMaterialBatch(item);
            fee.setPurchaseSettlement(settlement);
            settlement.addSettlementFee(fee);
            if (fee.getAmount() != null) {
                totalFeeAmount = totalFeeAmount.add(fee.getAmount());
            }
        }

        item.setTotalFeeAmount(totalFeeAmount);
        item.tidy();
        materialBatchRepository.save(item);

        var receipts = receiptRepository.findByPurchaseSettlement_Id(settlementId);
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto submit(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可提交");

        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);
        AssertionUtils.must(CollUtil.isNotEmpty(receipts), "请先添加收料批次");

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(true);
            }
            contractFeeRepository.saveAll(fees);
        }

        for (var receipt : receipts) {
            receipt.setIsSettled(true);
        }
        receiptRepository.saveAll(receipts);

        settlement.setStatus(PurchaseSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        ledgerManager.createLedgersForSettlement(settlement, receipts);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == PurchaseSettlementStatus.EFFECTIVE, "只有生效状态可撤销");

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);

        ledgerManager.deleteLedgersForSettlement(settlement, receipts);

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(false);
            }
            contractFeeRepository.saveAll(fees);
        }

        for (var receipt : receipts) {
            receipt.setIsSettled(false);
        }
        receiptRepository.saveAll(receipts);

        if (Boolean.TRUE.equals(settlement.getIsPaid())) {
            settlement.setIsPaid(false);
            settlement.setPaymentRequest(null);
        }

        settlement.setStatus(PurchaseSettlementStatus.CANCELED);
        settlementRepository.save(settlement);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可删除");

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);
        for (var receipt : receipts) {
            receipt.setPurchaseSettlement(null);
            receipt.setIsSettled(false);
        }
        receiptRepository.saveAll(receipts);

        materialBatchRepository.clearSettlementBySettlementId(id);

        settlementRepository.delete(settlement);
    }

    /**
     * 发票登记-选择结算单：分页查询全部结算条目（MaterialBatch）。
     *
     * - settlementNo：结算单号筛选
     * - materialKeyword：物料筛选（发票名/英文名/供应商品号）
     */
    @Transactional(readOnly = true)
    public Page<PurchaseSettlementPickReceiptItemDto> queryPickBatches(PurchaseSettlementPickReceiptItemQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialBatch.class)
            .and(true, (root, q, b) -> b.isNotNull(root.get(MaterialBatch.Fields.purchaseSettlement)))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> {
                var supJoin = root.join(MaterialBatch.Fields.supplier, JoinType.LEFT);
                return b.equal(supJoin.get(AbstractDomainRoot.Fields.id), query.getSupplierId());
            })
            .and(StrUtil.isNotBlank(query.getContractNo()), (root, q, b) -> {
                var receiptJoin = root.join(MaterialBatch.Fields.materialReceipt, JoinType.INNER);
                var contractJoin = receiptJoin.join(MaterialReceipt.Fields.purchaseOrder, JoinType.INNER);
                return b.like(contractJoin.get(PurchaseOrder.Fields.no).as(String.class), "%" + query.getContractNo().trim() + "%");
            })
            .and(StrUtil.isNotBlank(query.getReceiptNo()), (root, q, b) -> {
                var receiptJoin = root.join(MaterialBatch.Fields.materialReceipt, JoinType.INNER);
                return b.like(receiptJoin.get(MaterialReceipt.Fields.no).as(String.class), "%" + query.getReceiptNo().trim() + "%");
            })
            .and(StrUtil.isNotBlank(query.getSettlementNo()), (root, q, b) -> {
                String kw = query.getSettlementNo().trim();
                var settlementJoin = root.join(MaterialBatch.Fields.purchaseSettlement, JoinType.INNER);
                return b.like(settlementJoin.get(PurchaseSettlement.Fields.no).as(String.class), "%" + kw + "%");
            })
            .and(StrUtil.isNotBlank(query.getMaterialKeyword()), (root, q, b) -> {
                String kw = query.getMaterialKeyword().trim();
                var materialJoin = root.join(MaterialBatch.Fields.material, JoinType.LEFT);
                return b.or(
                    b.like(materialJoin.get(Material.Fields.invoiceName), "%" + kw + "%"),
                    b.like(materialJoin.get(Material.Fields.invoiceNameEn), "%" + kw + "%"),
                    b.like(materialJoin.get(Material.Fields.supplierArticle), "%" + kw + "%")
                );
            })
            .and(query.getExcludeItemIds() != null && !query.getExcludeItemIds().isEmpty(), (root, q, b) -> b.not(root.get(AbstractDomainRoot.Fields.id).in(query.getExcludeItemIds())))
            .getSpec();

        return materialBatchRepository.findAll(spec, pageable).map(converter::toPickBatchRow);
    }
}
