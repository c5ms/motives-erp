package com.motiveschina.erp.application.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialBatchConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.converter.OtherFeeConverter;
import com.motiveschina.erp.application.converter.PurchaseSettlementConverter;
import com.motiveschina.erp.application.converter.PurchaseSettlementFeeAllocationConverter;
import com.motiveschina.erp.application.converter.PurchaseSettlementFeeConverter;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementInvoiceMatchReceiptItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.command.PurchaseSettlementAllocateOtherFeeCommand;
import com.motiveschina.erp.application.model.command.PurchaseSettlementItemSettleCommand;
import com.motiveschina.erp.application.model.query.PurchaseSettlementPickReceiptItemQuery;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.manager.LedgerManager;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.domain.core.model.MaterialReceiveStatus;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.domain.financial.invoice.InvoiceMatchRequestItemRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeAllocationStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeCostStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.SettlementType;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFeeAllocation;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFeeAllocationRepository;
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
import com.motiveschina.erp.domain.core.model.SettlementProgress;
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
    private final OtherFeeRepository otherFeeRepository;
    private final PurchaseSettlementConverter converter;
    private final PurchaseSettlementFeeConverter feeConverter;
    private final PurchaseSettlementFeeAllocationConverter allocationConverter;
    private final PurchaseSettlementFeeAllocationRepository allocationRepository;
    private final MaterialReceiptConverter receiptConverter;
    private final MaterialBatchConverter materialBatchConverter;
    private final OtherFeeConverter otherFeeConverter;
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
    public List<MaterialReceiptDto> getReceipts(Long settlementId) {
        var receipts = receiptRepository.findByPurchaseSettlement_Id(settlementId);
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

        // 1. 查询扣补款明细（不含费用分摊）
        var feeMap = settlement.getSettlementFees().stream()
            .filter(f -> f.getMaterialBatch() != null)
            .collect(Collectors.groupingBy(f -> f.getMaterialBatch().getId()));

        // 2. 查询费用分摊明细
        var allocations = allocationRepository.findByPurchaseSettlement_Id(settlementId);
        var allocationMap = allocations.stream()
            .collect(Collectors.groupingBy(a -> a.getMaterialBatch().getId()));

        var receipts = receiptRepository.findByPurchaseSettlement_Id(settlementId);
        return receipts.stream()
            .sorted(Comparator.comparing(r -> r.getNo() != null ? r.getNo().toString() : ""))
            .flatMap(r -> r.getItems().stream())
            .map(item -> {
                var dto = materialBatchConverter.toDto(item);
                // 设置扣补款明细
                var fees = feeMap.getOrDefault(item.getId(), Collections.emptyList());
                dto.setFees(fees.stream().map(feeConverter::toDto).toList());
                // 设置费用分摊明细
                var itemAllocations = allocationMap.getOrDefault(item.getId(), Collections.emptyList());
                dto.setAllocations(itemAllocations.stream().map(allocationConverter::toDto).toList());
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
                    && receipt.getReceiveStatus() == MaterialReceiveStatus.RECEIVED,
                "收料单[" + receipt.getNo() + "]状态不是已生效或未完成收货，无法结算");
            AssertionUtils.must(receipt.getPurchaseSettlement() == null,
                "收料单[" + receipt.getNo() + "]已关联其他结算单");
            AssertionUtils.must(receipt.getPurchaseOrder().hasTheSameId(settlement.getPurchaseOrder().getId()),
                "收料单[" + receipt.getNo() + "]合同与结算单不一致");

            receipt.setPurchaseSettlement(settlement);
            for (var item : receipt.getItems()) {
                item.setPurchaseSettlement(settlement);
                item.setSettlementProgress(settlement.getStatus().getProgress());
            }
            receipt.setSettlementProgress(settlement.getStatus().getProgress());
        }
        receiptRepository.saveAll(receipts);
        materialBatchRepository.saveAll(receipts.stream().flatMap(r -> r.getItems().stream()).toList());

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
            item.setSettlementProgress(SettlementProgress.PENDING);
        }
        receipt.setSettlementProgress(SettlementProgress.PENDING);

        receiptRepository.save(receipt);
        materialBatchRepository.saveAll(receipt.getItems());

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

        settlement.setStatus(PurchaseSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(true);
            }
            contractFeeRepository.saveAll(fees);
        }



        for (var receipt : receipts) {
            for (MaterialBatch item : receipt.getItems()) {
                item.setSettlementProgress(settlement.getStatus().getProgress());
            }
            receipt.setSettlementProgress(settlement.getStatus().getProgress());
        }

        materialBatchRepository.saveAll(receipts.stream().flatMap(r -> r.getItems().stream()).toList());
        receiptRepository.saveAll(receipts);

        // 2. 校验关联费用是否已完全分摊
        if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
            var otherFees = otherFeeRepository.findByIdIn(settlement.getOtherFeeIds());
            for (var otherFee : otherFees) {
                AssertionUtils.must(otherFee.getAllocatedAmount() != null
                    && otherFee.getAllocatedAmount().compareTo(otherFee.getAmount()) == 0,
                    "费用[" + otherFee.getNo() + "]未完全分摊，请先完成分摊");
                otherFee.markSettlementEffective();
            }
            otherFeeRepository.saveAll(otherFees);
        }


        ledgerManager.createLedgersForSettlement(settlement, receipts);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == PurchaseSettlementStatus.EFFECTIVE, "只有生效状态可撤销");
        AssertionUtils.must(!Boolean.TRUE.equals(settlement.getIsPaid()), "已付款结算不可撤销");

        var receipts = receiptRepository.findByPurchaseSettlement_Id(id);

        ledgerManager.deleteLedgersForSettlement(settlement, receipts);

        // 1. 恢复关联费用状态为未关联
        if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
            var otherFees = otherFeeRepository.findByIdIn(settlement.getOtherFeeIds());
            for (var otherFee : otherFees) {
                otherFee.resetSettlementStatus();
            }
            otherFeeRepository.saveAll(otherFees);
        }

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(false);
            }
            contractFeeRepository.saveAll(fees);
        }

        for (var receipt : receipts) {
            for (MaterialBatch item : receipt.getItems()) {
                item.setSettlementProgress(settlement.getStatus().getProgress());
            }
            receipt.setSettlementProgress(settlement.getStatus().getProgress());
        }
        materialBatchRepository.saveAll(receipts.stream().flatMap(r -> r.getItems().stream()).toList());
        receiptRepository.saveAll(receipts);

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
            for (var item : receipt.getItems()) {
                item.setPurchaseSettlement(null);
                item.setSettlementProgress(SettlementProgress.PENDING);
            }
            receipt.setSettlementProgress(SettlementProgress.PENDING);
        }
        receiptRepository.saveAll(receipts);
        materialBatchRepository.saveAll(receipts.stream().flatMap(r -> r.getItems().stream()).toList());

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

    @Transactional(readOnly = true)
    public List<OtherFeeDto> listAvailableOtherFees(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可查询可关联费用");
        AssertionUtils.must(settlement.getSupplier() != null, "结算单供应商不能为空");

        var spec = Specifications.query(OtherFee.class)
            .and(true, (root, q, b) -> b.equal(root.get(OtherFee.Fields.status), OtherFeeStatus.SUBMITTED))
            .and(true, (root, q, b) -> b.equal(root.get(OtherFee.Fields.payeeType), PayeeType.SUPPLIER))
            .and(true, (root, q, b) -> b.equal(root.get(OtherFee.Fields.supplier).get("id"), settlement.getSupplier().getId()))
            .and(true, (root, q, b) -> b.equal(root.get(OtherFee.Fields.settlementFeeStatus), OtherFeeSettlementFeeStatus.NOT_ASSOCIATED))
            .and(true, (root, q, b) -> b.or(
                b.equal(root.get(OtherFee.Fields.costStatus), OtherFeeCostStatus.NOT_ASSOCIATED),
                b.isNull(root.get(OtherFee.Fields.costStatus))
            ))
            .getSpec();
        var otherFees = otherFeeRepository.findAll(spec);
        return otherFees.stream().map(otherFeeConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto includeOtherFee(Long settlementId, Long otherFeeId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可关联费用");
        var otherFee = otherFeeRepository.require(otherFeeId);

        AssertionUtils.must(otherFee.getStatus() == OtherFeeStatus.SUBMITTED, "费用未提交，不可关联");
        AssertionUtils.must(otherFee.getPayeeType() == PayeeType.SUPPLIER, "收款方不是供应商，无法关联采购结算");
        AssertionUtils.must(otherFee.getSupplier() != null && otherFee.getSupplier().getId().equals(settlement.getSupplier().getId()), "收款方不一致");
        AssertionUtils.must(otherFee.getPurchaseSettlementId() == null, "费用已关联其他采购结算");
        AssertionUtils.must(otherFee.getProductionSettlementId() == null, "费用已关联加工费结算，不可关联采购结算");
        AssertionUtils.must(otherFee.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED || otherFee.getCostStatus() == null, "费用已计入走货成本，不可关联结算");
        AssertionUtils.must(otherFee.getPaymentRequest() == null, "费用已关联付款申请，不可关联结算");
        AssertionUtils.must(!Boolean.TRUE.equals(otherFee.getIsPaid()), "费用已付款，不可关联结算");

        otherFee.setPurchaseSettlementId(settlementId);
        otherFee.setSettlementType(SettlementType.PURCHASE);
        otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.ASSOCIATED_PENDING);

        if (!settlement.getOtherFeeIds().contains(otherFeeId)) {
            settlement.getOtherFeeIds().add(otherFeeId);
        }
        if (settlement.getTotalOtherFeeAmount() == null) {
            settlement.setTotalOtherFeeAmount(otherFee.getAmount());
        } else {
            settlement.setTotalOtherFeeAmount(settlement.getTotalOtherFeeAmount().add(otherFee.getAmount()));
        }

        otherFeeRepository.save(otherFee);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto removeOtherFee(Long settlementId, Long otherFeeId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可移除费用关联");
        var otherFee = otherFeeRepository.require(otherFeeId);

        AssertionUtils.must(otherFee.getPurchaseSettlementId() != null && otherFee.getPurchaseSettlementId().equals(settlementId), "费用未关联该结算单");
        AssertionUtils.must(otherFee.getCostStatus() != OtherFeeCostStatus.ASSOCIATED, "费用已计入成本，需先撤销成本计入");

        // 1. 清除费用分摊明细，并重置批次分摊金额
        var allocationsToRemove = allocationRepository.findByPurchaseSettlement_IdAndOtherFeeId(settlementId, otherFeeId);
        for (var allocation : allocationsToRemove) {
            if (allocation.getMaterialBatch() != null) {
                var batch = allocation.getMaterialBatch();
                batch.setAllocatedFeeAmount(NumberUtil.sub(batch.getAllocatedFeeAmount(), allocation.getAmount()));
                batch.tidy();
                materialBatchRepository.save(batch);
            }
        }
        allocationRepository.deleteByPurchaseSettlement_IdAndOtherFeeId(settlementId, otherFeeId);

        // 2. 从结算单移除费用关联
        settlement.getOtherFeeIds().remove(otherFeeId);
        if (settlement.getTotalOtherFeeAmount() != null) {
            settlement.setTotalOtherFeeAmount(settlement.getTotalOtherFeeAmount().subtract(otherFee.getAmount()));
        }
        if (Boolean.TRUE.equals(otherFee.getIsPaid()) && settlement.getPaidOtherFeeOffsetAmount() != null) {
            settlement.setPaidOtherFeeOffsetAmount(settlement.getPaidOtherFeeOffsetAmount().subtract(otherFee.getSettlementPaidOffsetAmount()));
        }

        // 3. 重置费用状态
        otherFee.setPurchaseSettlementId(null);
        otherFee.setSettlementType(null);
        otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.NOT_ASSOCIATED);
        otherFee.setSettlementPaidOffsetAmount(null);
        otherFee.setAllocatedAmount(BigDecimal.ZERO);
        otherFee.setAllocationStatus(OtherFeeAllocationStatus.UNALLOCATED);

        otherFeeRepository.save(otherFee);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseSettlementDto allocateOtherFee(PurchaseSettlementAllocateOtherFeeCommand command) {
        var settlement = settlementRepository.require(command.getSettlementId());
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可分摊费用");
        var otherFee = otherFeeRepository.require(command.getOtherFeeId());

        AssertionUtils.must(otherFee.getPurchaseSettlementId() != null && otherFee.getPurchaseSettlementId().equals(command.getSettlementId()), "费用未关联该结算单");

        BigDecimal totalAllocateAmount = command.getItems().stream()
            .map(PurchaseSettlementAllocateOtherFeeCommand.Item::getAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        AssertionUtils.must(totalAllocateAmount.compareTo(otherFee.getAmount()) == 0, "分摊金额必须等于费用总额");

        // 1. 先清除该费用的旧分摊记录，并重置批次分摊金额
        var oldAllocations = allocationRepository.findByPurchaseSettlement_IdAndOtherFeeId(command.getSettlementId(), command.getOtherFeeId());
        for (var oldAllocation : oldAllocations) {
            if (oldAllocation.getMaterialBatch() != null) {
                var batch = oldAllocation.getMaterialBatch();
                batch.setAllocatedFeeAmount(NumberUtil.sub(batch.getAllocatedFeeAmount(), oldAllocation.getAmount()));
                batch.tidy();
                materialBatchRepository.save(batch);
            }
        }
        allocationRepository.deleteByPurchaseSettlement_IdAndOtherFeeId(command.getSettlementId(), command.getOtherFeeId());

        // 2. 创建新分摊记录并累加批次分摊金额
        for (var item : command.getItems()) {
            var batch = materialBatchRepository.require(item.getMaterialBatchId());
            AssertionUtils.must(batch.getPurchaseSettlement() != null && batch.getPurchaseSettlement().getId().equals(command.getSettlementId()), "物料批次未关联该结算单");

            var allocation = new PurchaseSettlementFeeAllocation();
            allocation.setPurchaseSettlement(settlement);
            allocation.setMaterialBatch(batch);
            allocation.setOtherFeeId(command.getOtherFeeId());
            allocation.setAmount(item.getAmount());
            allocationRepository.save(allocation);

            // 3. 累加分摊金额到批次并重新计算开票单价
            batch.setAllocatedFeeAmount(NumberUtil.add(batch.getAllocatedFeeAmount(), item.getAmount()));
            batch.tidy();
            materialBatchRepository.save(batch);
        }

        // 4. 更新费用已分摊金额
        otherFee.setAllocatedAmount(totalAllocateAmount);
        otherFee.setAllocationStatus(OtherFeeAllocationStatus.ALLOCATED);
        otherFeeRepository.save(otherFee);

        // 5. 重新计算结算单总金额
        var receipts = receiptRepository.findByPurchaseSettlement_Id(command.getSettlementId());
        var contractFees = settlement.getPurchaseOrder() != null
            ? settlement.getPurchaseOrder().getFees()
            : Collections.<PurchaseOrderFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);

        return getById(command.getSettlementId()).orElse(null);
    }
}
