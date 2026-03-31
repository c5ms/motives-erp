package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptItemConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseSettlementConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseSettlementFeeConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementInvoiceMatchReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseSettlementPickReceiptItemQuery;
import com.motiveschina.erp.application.model.query.MaterialPurchaseSettlementQuery;
import com.motiveschina.erp.application.service.manager.LedgerManager;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItemRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFeeRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementFee;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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
public class MaterialPurchaseSettlementService {

    private final MaterialPurchaseSettlementRepository settlementRepository;
    private final MaterialPurchaseContractRepository contractRepository;
    private final MaterialPurchaseContractFeeRepository contractFeeRepository;
    private final MaterialPurchaseReceiptRepository receiptRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final MaterialPurchaseSettlementConverter converter;
    private final MaterialPurchaseSettlementFeeConverter feeConverter;
    private final MaterialPurchaseReceiptConverter receiptConverter;
    private final MaterialPurchaseReceiptItemConverter receiptItemConverter;
    private final PurchaseManager purchaseManager;
    private final InvoiceMatchRequestItemRepository invoiceMatchRequestItemRepository;
    private final LedgerManager ledgerManager;
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto create(Long contractId) {
        var contract = contractRepository.require(contractId);
        var settlement = MaterialPurchaseSettlement.create(contract);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_SETTLEMENT));
        settlementRepository.save(settlement);
        return converter.toDtoWithReceipts(settlement, Collections.emptyList(), contract.getFees());
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto save(MaterialPurchaseSettlementDto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        settlement.setSettlementDate(dto.getSettlementDate());
        settlement.setSettler(dto.getSettler());
        settlement.setRemark(dto.getRemark());
        settlementRepository.save(settlement);

        return getById(dto.getId()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseReceiptDto> availableReceipts(Long contractId) {
        var receipts = receiptRepository.findAvailableForSettlement(contractId);
        return receipts.stream()
            .map(receiptConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseReceiptDto> listAvailableReceipts(Long contractId) {
        var receipts = receiptRepository.findAvailableForSettlement(contractId);
        return receipts.stream()
            .map(receiptConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseReceiptItemDto> listBoundReceiptItems(Long settlementId) {
        var settlement = settlementRepository.findWithFeesById(settlementId).orElse(null);
        if (settlement == null) {
            return Collections.emptyList();
        }

        var feeMap = settlement.getSettlementFees().stream()
            .filter(f -> f.getItem() != null)
            .collect(Collectors.groupingBy(f -> f.getItem().getId()));

        var receipts = receiptRepository.findBySettlementId(settlementId);
        return receipts.stream()
            .sorted(Comparator.comparing(r -> r.getNo() != null ? r.getNo().toString() : ""))
            .flatMap(r -> r.getItems().stream())
            .map(item -> {
                var dto = receiptItemConverter.toDto(item);
                var fees = feeMap.getOrDefault(item.getId(), Collections.emptyList());
                dto.setFees(fees.stream().map(feeConverter::toDto).toList());
                return dto;
            })
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto addReceipts(Long settlementId, List<Long> receiptIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var receipts = receiptRepository.findAllById(receiptIds);
        for (var receipt : receipts) {
            AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE,
                "收料单[" + receipt.getNo() + "]状态不是已生效");
            AssertionUtils.must(receipt.getSettlement() == null,
                "收料单[" + receipt.getNo() + "]已关联其他结算单");
            AssertionUtils.must(receipt.getContract().hasTheSameId(settlement.getContract().getId()),
                "收料单[" + receipt.getNo() + "]合同与结算单不一致");

            receipt.setSettlement(settlement);
            for (var item : receipt.getItems()) {
                item.setSettlement(settlement);
            }
        }
        receiptRepository.saveAll(receipts);

        var allReceipts = receiptRepository.findBySettlementId(settlementId);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(allReceipts, contractFees);
        settlementRepository.save(settlement);

        return converter.toDtoWithReceipts(settlement, allReceipts, contractFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto removeReceipt(Long settlementId, Long receiptId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var receipt = receiptRepository.require(receiptId);
        AssertionUtils.must(receipt.getSettlement() != null && receipt.getSettlement().hasTheSameId(settlementId),
            "收料单未关联该结算单");

        receipt.setSettlement(null);
        for (var item : receipt.getItems()) {
            item.setSettlement(null);
        }
        receiptRepository.save(receipt);

        var allReceipts = receiptRepository.findBySettlementId(settlementId);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(allReceipts, contractFees);
        settlementRepository.save(settlement);

        return converter.toDtoWithReceipts(settlement, allReceipts, contractFees);
    }



    @Transactional(readOnly = true)
    public List<MaterialPurchaseSettlementInvoiceMatchReceiptItemDto> listInvoiceMatchReceiptItems(Long settlementId) {
        if (settlementId == null) {
            return List.of();
        }
        var matchItems = invoiceMatchRequestItemRepository.findAllByMaterialPurchaseSettlementId(settlementId);
        if (matchItems.isEmpty()) {
            return List.of();
        }

        var receiptItemIds = matchItems.stream()
            .map(x -> x.getMaterialPurchaseReceiptItemId())
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        var receiptItems = receiptItemRepository.findAllByIdInWithSettlementAndReceipt(receiptItemIds);
        var receiptItemById = receiptItems.stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(x -> x.getId(), x -> x, (a, b) -> a));

        return matchItems.stream().map(mi -> {
            var dto = new MaterialPurchaseSettlementInvoiceMatchReceiptItemDto();
            dto.setMatchItemId(mi.getId());
            dto.setRequestId(mi.getRequest() != null ? mi.getRequest().getId() : null);
            dto.setRequestNo(mi.getRequest() != null && mi.getRequest().getNo() != null ? mi.getRequest().getNo().toString() : null);
            dto.setInvoiceDetails(mi.getInvoiceDetails() != null
                ? mi.getInvoiceDetails().stream().map(x -> x != null ? x.getInvoiceId() : null).filter(Objects::nonNull).toList()
                : List.of());

            Long rid = mi.getMaterialPurchaseReceiptItemId();
            dto.setReceiptItemId(rid);
            var item = rid != null ? receiptItemById.get(rid) : null;
            if (item != null) {
                if (item.getSettlement() != null && item.getSettlement().getNo() != null) {
                    dto.setSettlementNo(item.getSettlement().getNo().toString());
                }
                if (item.getReceipt() != null && item.getReceipt().getNo() != null) {
                    dto.setReceiptNo(item.getReceipt().getNo().toString());
                }
                if (item.getReceipt() != null && item.getReceipt().getContract() != null && item.getReceipt().getContract().getNo() != null) {
                    dto.setContractNo(item.getReceipt().getContract().getNo().toString());
                }
                dto.setItem(receiptItemConverter.toDto(item));
            }
            return dto;
        }).toList();
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseSettlementDto> getById(Long id) {
        return settlementRepository.findWithContractFeesById(id)
            .map(s -> {
                var receipts = receiptRepository.findBySettlementId(s.getId());
                var contractFees = s.getContract() != null
                    ? s.getContract().getFees()
                    : Collections.<MaterialPurchaseContractFee>emptyList();
                return converter.toDtoWithReceipts(s, receipts, contractFees);
            });
    }

    @Transactional(readOnly = true)
    public Optional<MaterialPurchaseSettlementDto> getByReceiptId(Long receiptId) {
        return settlementRepository.findByReceiptId(receiptId)
            .map(s -> {
                var receipts = receiptRepository.findBySettlementId(s.getId());
                var contractFees = s.getContract() != null
                    ? s.getContract().getFees()
                    : Collections.<MaterialPurchaseContractFee>emptyList();
                return converter.toDtoWithReceipts(s, receipts, contractFees);
            });
    }

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseSettlementDto> query(MaterialPurchaseSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseSettlement.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(MaterialPurchaseSettlement.Fields.no), query.getNo().toString()))
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(MaterialPurchaseSettlement.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(MaterialPurchaseSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getSupplierId()),
                (root, q, b) -> b.equal(root.get(MaterialPurchaseSettlement.Fields.supplier).get("id"), query.getSupplierId()))
            .and(Objects.nonNull(query.getContractId()),
                (root, q, b) -> b.equal(root.get(MaterialPurchaseSettlement.Fields.contract).get("id"), query.getContractId()))
            .and(StrUtil.isNotBlank(query.getContractNo()),
                (root, q, b) -> b.like(root.get(MaterialPurchaseSettlement.Fields.contract).get("no").as(String.class), "%" + query.getContractNo() + "%"))
            .getSpec();
        return settlementRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto updateItems(Long id, List<MaterialPurchaseReceiptItemDto> itemDtos) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        for (var itemDto : itemDtos) {
            var itemOpt = receiptRepository.findById(itemDto.getReceiptId())
                .flatMap(r -> r.findItem(itemDto.getId()));
            itemOpt.ifPresent(item -> {
                var settledQty = itemDto.getSettledQty() != null ? itemDto.getSettledQty() : BigDecimal.ZERO;
                var settleUnitPrice = itemDto.getSettledUnitPrice() != null ? itemDto.getSettledUnitPrice() : item.getContractUnitPrice();
                var settleRemark = itemDto.getSettlementRemark();
                var totalFeeAmount = item.getTotalFeeAmount();
                item.settle(settledQty, settleUnitPrice, totalFeeAmount, settleRemark);
            });
        }

        var receipts = receiptRepository.findBySettlementId(id);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        purchaseManager.refreshContractReceiptTotals(settlement.getContract());
        return converter.toDtoWithReceipts(settlement, receipts, contractFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto selectContractFees(Long id, List<Long> contractFeeIds) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        if (CollUtil.isNotEmpty(contractFeeIds)) {
            var fees = contractFeeRepository.findAllById(contractFeeIds);
            for (var fee : fees) {
                AssertionUtils.must(!Boolean.TRUE.equals(fee.getIsSettled()), "费用[" + fee.getFeeType() + "]已被其他结算单结算");
            }
            settlement.setContractFeeIds(contractFeeIds);
        } else {
            settlement.setContractFeeIds(new ArrayList<>());
        }

        var receipts = receiptRepository.findBySettlementId(id);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto addFee(Long id, MaterialPurchaseSettlementFeeDto feeDto) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var fee = feeConverter.toEntity(feeDto);
        settlement.addSettlementFee(fee);

        var receipts = receiptRepository.findBySettlementId(id);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto updateFee(Long id, MaterialPurchaseSettlementFeeDto feeDto) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        settlement.getSettlementFees().stream()
            .filter(f -> f.hasTheSameId(feeDto.getId()))
            .findFirst()
            .ifPresent(fee -> {
                fee.setFeeType(feeDto.getFeeType());
                fee.setAmount(feeDto.getAmount());
                fee.setRemark(feeDto.getRemark());
            });

        var receipts = receiptRepository.findBySettlementId(id);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto removeFee(Long id, Long feeId) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        settlement.removeSettlementFee(feeId);

        var receipts = receiptRepository.findBySettlementId(id);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);
        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto updateItemFees(Long settlementId, Long itemId, List<MaterialPurchaseSettlementFeeDto> feeDtos) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var item = receiptItemRepository.require(itemId);
        AssertionUtils.must(item.getSettlement() != null && item.getSettlement().hasTheSameId(settlementId),
            "收料批次未关联该结算单");

        settlement.removeItemFees(itemId);

        BigDecimal totalFeeAmount = BigDecimal.ZERO;
        for (var dto : feeDtos) {
            var fee = feeConverter.toEntity(dto);
            fee.setId(null);
            fee.setVersion(null);
            fee.setItem(item);
            fee.setSettlement(settlement);
            settlement.addSettlementFee(fee);
            if (fee.getAmount() != null) {
                totalFeeAmount = totalFeeAmount.add(fee.getAmount());
            }
        }

        item.setTotalFeeAmount(totalFeeAmount);
        item.tidy();
        receiptItemRepository.save(item);

        var receipts = receiptRepository.findBySettlementId(settlementId);
        var contractFees = settlement.getContract() != null
            ? settlement.getContract().getFees()
            : Collections.<MaterialPurchaseContractFee>emptyList();
        settlement.calculateTotalAmount(receipts, contractFees);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto submit(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可提交");

        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");

        var receipts = receiptRepository.findBySettlementId(id);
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

        settlement.setStatus(MaterialPurchaseSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        ledgerManager.createLedgersForSettlement(settlement, receipts);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseSettlementDto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.EFFECTIVE, "只有生效状态可撤销");

        var receipts = receiptRepository.findBySettlementId(id);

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

        settlement.setStatus(MaterialPurchaseSettlementStatus.CANCELED);
        settlementRepository.save(settlement);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT
            || settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED, "只有草稿或撤销状态可删除");

        var receipts = receiptRepository.findBySettlementId(id);
        for (var receipt : receipts) {
            receipt.setSettlement(null);
            receipt.setIsSettled(false);
        }
        receiptRepository.saveAll(receipts);

        receiptItemRepository.clearSettlementBySettlementId(id);

        settlementRepository.delete(settlement);
    }

    /**
     * 发票登记-选择结算单：分页查询全部结算条目（MaterialPurchaseReceiptItem）。
     *
     * - settlementNo：结算单号筛选
     * - materialKeyword：物料筛选（发票名/英文名/供应商品号）
     */
    @Transactional(readOnly = true)
    public Page<MaterialPurchaseSettlementPickReceiptItemDto> queryPickReceiptItems(MaterialPurchaseSettlementPickReceiptItemQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseReceiptItem.class)
            .and(true, (root, q, b) -> b.isNotNull(root.get(MaterialPurchaseReceiptItem.Fields.settlement)))
            .and(Objects.nonNull(query.getSupplierId()), (root, q, b) -> {
                var supJoin = root.join(MaterialPurchaseReceiptItem.Fields.supplier, JoinType.LEFT);
                return b.equal(supJoin.get(AbstractDomainRoot.Fields.id), query.getSupplierId());
            })
            .and(StrUtil.isNotBlank(query.getContractNo()), (root, q, b) -> {
                var receiptJoin = root.join(MaterialPurchaseReceiptItem.Fields.receipt, JoinType.INNER);
                var contractJoin = receiptJoin.join(MaterialPurchaseReceipt.Fields.contract, JoinType.INNER);
                return b.like(contractJoin.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + query.getContractNo().trim() + "%");
            })
            .and(StrUtil.isNotBlank(query.getReceiptNo()), (root, q, b) -> {
                var receiptJoin = root.join(MaterialPurchaseReceiptItem.Fields.receipt, JoinType.INNER);
                return b.like(receiptJoin.get(MaterialPurchaseReceipt.Fields.no).as(String.class), "%" + query.getReceiptNo().trim() + "%");
            })
            .and(StrUtil.isNotBlank(query.getSettlementNo()), (root, q, b) -> {
                String kw = query.getSettlementNo().trim();
                var settlementJoin = root.join(MaterialPurchaseReceiptItem.Fields.settlement, JoinType.INNER);
                return b.like(settlementJoin.get(MaterialPurchaseSettlement.Fields.no).as(String.class), "%" + kw + "%");
            })
            .and(StrUtil.isNotBlank(query.getMaterialKeyword()), (root, q, b) -> {
                String kw = query.getMaterialKeyword().trim();
                var materialJoin = root.join(MaterialPurchaseReceiptItem.Fields.material, JoinType.LEFT);
                return b.or(
                    b.like(materialJoin.get(Material.Fields.invoiceName), "%" + kw + "%"),
                    b.like(materialJoin.get(Material.Fields.invoiceNameEn), "%" + kw + "%"),
                    b.like(materialJoin.get(Material.Fields.supplierArticle), "%" + kw + "%")
                );
            })
            .and(query.getExcludeItemIds() != null && !query.getExcludeItemIds().isEmpty(), (root, q, b) -> {
                return b.not(root.get(AbstractDomainRoot.Fields.id).in(query.getExcludeItemIds()));
            })
            .getSpec();

        return receiptItemRepository.findAll(spec, pageable).map(converter::toPickReceiptItemRow);
    }
}
