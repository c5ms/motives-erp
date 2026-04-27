package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCostFreight;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCostRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.cost.FeeTypeCate;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransaction;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransactionRepository;
import com.motiveschina.erp.domain.shared.constants.Currency;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 成本计算器
 * <p>
 * 负责：成本计算（FIFO）、成本生效/撤销、成本汇总生成
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：消耗数量 = 台账数量 × 换算率</li>
 *   <li>公式：成本金额 = 台账数量 × 开票单价</li>
 *   <li>规则：FIFO按结算日期排序，先入先出扣减台账余额</li>
 *   <li>规则：末次出货清空所有台账余额，不计消耗数量</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>添加出货单 → calculateMaterialCosts → BulkShipmentCostService.addShipments()</li>
 *   <li>成本生效 → applyShipmentCost → BulkShipmentCostService.submit()</li>
 *   <li>成本撤销 → revokeShipmentCost → BulkShipmentCostService.revoke()</li>
 *   <li>汇总生成 → generateSummary → BulkShipmentCostService.submit()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class CostCalculator {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerTransactionRepository transactionRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final BulkShipmentCompanyCostRepository companyCostRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final MaterialCalculator materialCalculator;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;


    // ==================== 成本计算（FIFO） ====================

    /**
     * 计算出货物料成本
     * <p>
     * 场景：添加出货单到成本单时，计算物料消耗成本
     * <br>
     * 流程：解析BOM物料 → 区分末次/普通出货 → FIFO计算成本明细
     * </p>
     */
    public List<BulkMaterialCost> calculateMaterialCosts(BulkShipment bulkShipment) {
        AssertionUtils.must(bulkShipment != null, "出货单不能为空");
        AssertionUtils.must(bulkShipment.getProductionSchedule() != null, "出货单未关联排产");

        var schedule = bulkShipment.getProductionSchedule();
        var items = bulkShipment.getItems();
        AssertionUtils.must(items != null && !items.isEmpty(), "出货明细不能为空");

        var bomId = schedule.getBulkOrder().getBom().getId();
        var bulkMaterials = bulkMaterialRepository.findByBomIdAndConfirmed(bomId);
        var scheduleId = schedule.getId();
        var isFinal = Boolean.TRUE.equals(bulkShipment.getIsFinal());

        // 规则：末次出货清空该排产所有台账余额，生成成本明细
        if (isFinal) {
            return calculateFinalShipmentCosts(scheduleId, materialCalculator.resolveMaterialIds(bulkMaterials, items));
        }

        Map<Long, BigDecimal> materialConsumption = materialCalculator.calculateMaterialConsumption(bulkMaterials, items);
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var entry : materialConsumption.entrySet()) {
            result.addAll(calculateFifoCosts(scheduleId, entry.getKey(), entry.getValue()));
        }
        return result;
    }

    // ==================== 成本生效/撤销 ====================

    /**
     * 生效出货成本
     * <p>
     * 场景：成本单提交生效时，将物料成本写入台账
     * <br>
     * 流程：校验未重复生效 → 设置出货日期 → 台账出库登记 → 保存交易记录
     * </p>
     */
    public void applyShipmentCost(List<BulkMaterialCost> materialCosts, LocalDate shipDate) {
        for (var cost : materialCosts) {
            var existing = transactionRepository.findByBulkMaterialCostId(cost.getId());
            // 规则：每条成本明细只能生效一次
            AssertionUtils.must(existing.isEmpty(), "物料成本已生效，不可重复操作: " + cost.getId());

            cost.setShipDate(shipDate);

            var ledger = ledgerRepository.findByReceiptItemId(cost.getReceiptItem().getId())
                .orElseThrow(() -> new IllegalStateException("台账不存在，无法生效成本: 收料明细ID=" + cost.getReceiptItem().getId()));

            var transaction = MaterialLedgerTransaction.out(
                MaterialLedgerBizType.BULK_SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate);
            transaction.setLedger(ledger);
            transaction.setBulkMaterialCostId(cost.getId());
            transactionRepository.save(transaction);

            ledger.ledgerOut(MaterialLedgerBizType.BULK_SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate, cost.getId());
            ledgerRepository.save(ledger);
        }
    }

    /**
     * 撤销出货成本
     * <p>
     * 场景：成本单撤销时，回退台账出库记录
     * <br>
     * 流程：查询交易记录 → 删除交易 → 重算台账余额
     * </p>
     */
    public void revokeShipmentCost(List<BulkMaterialCost> materialCosts) {
        for (var cost : materialCosts) {
            var transactions = transactionRepository.findByBulkMaterialCostId(cost.getId());
            for (var transaction : transactions) {
                var ledger = transaction.getLedger();
                transactionRepository.delete(transaction);

                ledger.getTransactions().removeIf(t -> t.getId().equals(transaction.getId()));
                ledger.recalculateBalance();
                ledgerRepository.save(ledger);
            }
        }
    }

    // ==================== 成本汇总 ====================

    /**
     * 生成成本各主体费用明细
     * <p>
     * 场景：成本单生效后，为每个出货单生成各主体费用明细用于利润分析
     * <br>
     * 流程：删除旧明细 → 按出货单生成各主体费用明细
     * </p>
     */
    public void generateSummary(BulkShipmentCost cost) {
        AssertionUtils.must(cost != null, "成本单不能为空");

        // 删除旧的费用明细
        deleteSummary(cost.getId());

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());

        var rateMap = cost.getRateMap();
        var cnyRate = rateMap.get(Currency.CNY);

        Map<Long, List<BulkMaterialCost>> materialCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipment().getId()));

        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment = cost.getShippingCostDetails().stream()
            .filter(d -> d.getBulkShipment() != null)
            .collect(Collectors.groupingBy(d -> d.getBulkShipment().getId()));

        Map<Long, List<BulkMaterialCostFreight>> freightCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null && mc.getFreightCosts() != null)
            .flatMap(mc -> mc.getFreightCosts().stream()
                .map(f -> new Object[]{mc.getBulkShipment().getId(), f}))
            .collect(Collectors.groupingBy(
                arr -> (Long) arr[0],
                Collectors.mapping(arr -> (BulkMaterialCostFreight) arr[1], Collectors.toList())));

        for (var shipment : shipments) {
            buildCompanyCosts(shipment, 
                materialCostsByShipment.getOrDefault(shipment.getId(), List.of()), 
                shippingDetailsByShipment.getOrDefault(shipment.getId(), List.of()),
                freightCostsByShipment.getOrDefault(shipment.getId(), List.of()),
                cnyRate);
        }
    }

    /**
     * 删除成本各主体费用明细
     * <p>
     * 场景：成本单撤销时，删除费用明细
     * </p>
     */
    public void deleteSummary(Long costId) {
        companyCostRepository.deleteByShipmentCostId(costId);
    }

    // ==================== 私有方法（FIFO 算法） ====================

    /**
     * FIFO成本计算
     * <p>
     * 场景：普通出货时，按FIFO算法计算成本明细
     * <br>
     * 流程：查找台账 → 按结算日期排序 → 先入先出扣减 → 生成成本明细
     * </p>
     */
    private List<BulkMaterialCost> calculateFifoCosts(Long scheduleId, Long materialId, BigDecimal requiredConsumeQty) {
        var ledgers = findLedgersSortedBySettlementDate(scheduleId, materialId);
        if (ledgers.isEmpty()) return List.of();

        var conversionRate = getConversionRate(ledgers);
        // 公式：remainingLedgerQty = requiredConsumeQty / conversionRate
        var remainingLedgerQty = NumberUtil.div(requiredConsumeQty, conversionRate);

        List<BulkMaterialCost> result = new ArrayList<>();
        for (var ledger : ledgers) {
            var availableQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(availableQty, BigDecimal.ZERO)) continue;

            // 公式：deductLedgerQty = min(remainingLedgerQty, availableQty)
            var deductLedgerQty = NumberUtil.min(remainingLedgerQty, availableQty);
            // 公式：deductConsumeQty = deductLedgerQty × conversionRate
            var deductConsumeQty = NumberUtil.mul(deductLedgerQty, conversionRate);
            result.add(buildMaterialCost(ledger, deductConsumeQty, deductLedgerQty, conversionRate));

            // 公式：remainingLedgerQty = remainingLedgerQty - deductLedgerQty
            remainingLedgerQty = NumberUtil.sub(remainingLedgerQty, deductLedgerQty);
            if (NumberUtil.isLessOrEqual(remainingLedgerQty, BigDecimal.ZERO)) break;
        }
        return result;
    }

    /**
     * 末次出货成本计算
     * <p>
     * 场景：末次出货时，清空该排产所有台账余额
     * <br>
     * 流程：查找台账 → 清空余额 → 生成成本明细
     * </p>
     */
    private List<BulkMaterialCost> calculateFinalShipmentCosts(Long scheduleId, Set<Long> materialIds) {
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var materialId : materialIds) {
            var ledgers = findLedgers(scheduleId, materialId);
            if (ledgers.isEmpty()) continue;

            var conversionRate = getConversionRate(ledgers);
            for (var ledger : ledgers) {
                var ledgerQty = ledger.getBalanceQty();
                // 规则：余额 > 0 才生成成本明细
                if (NumberUtil.isLessOrEqual(ledgerQty, BigDecimal.ZERO)) continue;

                // 公式：consumeQty = ledgerQty × conversionRate
                var consumeQty = NumberUtil.mul(ledgerQty, conversionRate);
                result.add(buildMaterialCost(ledger, consumeQty, ledgerQty, conversionRate));
            }
        }
        return result;
    }

    /**
     * 构建物料成本明细
     * <p>
     * 场景：FIFO/末次出货时，构建成本明细对象
     * <br>
     * 流程：从台账继承业务属性 → 设置数量和金额 → 计算成本
     * </p>
     */
    private BulkMaterialCost buildMaterialCost(MaterialLedger ledger, BigDecimal consumeQty, BigDecimal ledgerQty, BigDecimal conversionRate) {
        var receiptItem = ledger.getReceiptItem();
        // 物料获取优先级：receiptItem.material → ledger.material → contractEntry.material（最可靠）
        var material = receiptItem.getMaterial();
        if (material == null) {
            material = ledger.getMaterial();
        }
        if (material == null && receiptItem.getContractEntry() != null) {
            material = receiptItem.getContractEntry().getMaterial();
        }
        var receipt = receiptItem.getReceipt();
        var contract = receipt != null ? receipt.getContract() : null;

        var cost = new BulkMaterialCost();
        cost.setReceiptItem(receiptItem);
        cost.setReceipt(receipt);
        cost.setSettlement(receiptItem.getSettlement());
        cost.setProductionSchedule(receiptItem.getProductionSchedule());
        cost.setMaterial(material);
        cost.setSupplier(receiptItem.getSupplier());
        cost.setFactory(receiptItem.getReceiveFactory());
        cost.setCustomer(receiptItem.getCustomer());
        cost.setStyle(receiptItem.getStyle());
        cost.setBulkOrder(receiptItem.getBulkOrder());
        cost.setContract(contract);
        cost.setCompany(contract != null ? contract.getCompany() : null);
        cost.setCurrency(contract != null ? contract.getCurrency() : null);
        cost.setTaxRate(contract != null ? contract.getTaxRate() : null);

        cost.setMaterialColor(material != null ? material.getColor() : null);
        cost.setMaterialColorEn(material != null ? material.getColorEn() : null);
        cost.setMaterialCategory(material != null ? material.getCategory() : null);
        cost.setContractNo(contract != null ? contract.getNo() : null);

        cost.setConversionRate(conversionRate);
        cost.setPurchaseUnit(material != null ? material.getPurchaseUnit() : null);
        cost.setBaseUnit(material != null ? material.getBaseUnit() : null);
        cost.setConsumeQty(consumeQty);
        cost.setLedgerQty(ledgerQty);
        cost.setInvoiceUnitPrice(receiptItem.getInvoiceUnitPrice());
        // 规则：从台账继承收料明细的所有业务属性
        cost.calculateAmount();

        return cost;
    }

    private List<MaterialLedger> findLedgers(Long scheduleId, Long materialId) {
        return ledgerRepository.findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
            scheduleId, materialId, BigDecimal.ZERO);
    }

    private List<MaterialLedger> findLedgersSortedBySettlementDate(Long scheduleId, Long materialId) {
        return findLedgers(scheduleId, materialId).stream()
            .sorted(Comparator.comparing(
                ledger -> ledger.getSettlement().getSettlementDate(),
                Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private BigDecimal getConversionRate(List<MaterialLedger> ledgers) {
        if (ledgers.isEmpty()) return BigDecimal.ONE;
        var material = ledgers.get(0).getMaterial();
        return material != null && material.getConversionRate() != null
            ? material.getConversionRate()
            : BigDecimal.ONE;
    }

    // ==================== 私有方法（汇总计算） ====================

    /**
     * 构建出货单的各主体费用明细
     * <p>
     * 场景：成本汇总时，为每个出货单生成各主体费用明细
     * <br>
     * 流程：按公司分组 → 区分面料/辅料/加工费/出运费用 → 计算USD金额 → 计算利润
     * </p>
     */
    private void buildCompanyCosts(
        BulkShipment shipment,
        List<BulkMaterialCost> materialCosts,
        List<BulkShipmentCostDetail> shippingDetails,
        List<BulkMaterialCostFreight> freightCosts,
        BigDecimal rate
    ) {
        // 规则：买方从订舱获取，买方唯一不分摊
        Long buyerId = null;
        String buyerName = null;
        if (shipment.getDeliveryBookingId() != null) {
            var booking = deliveryBookingRepository.findById(shipment.getDeliveryBookingId()).orElse(null);
            if (booking != null && booking.getBuyer() != null) {
                buyerId = booking.getBuyer().getId();
                buyerName = booking.getBuyer().getShortName() != null 
                    ? booking.getBuyer().getShortName() 
                    : booking.getBuyer().getName();
            }
        }

        // 获取物料出运报关单价映射
        var receiptItemIds = materialCosts.stream()
            .filter(mc -> mc.getReceiptItem() != null)
            .map(mc -> mc.getReceiptItem().getId())
            .distinct()
            .toList();
        Map<Long, BigDecimal> customsUnitPriceMap = new java.util.HashMap<>();
        if (!receiptItemIds.isEmpty()) {
            var materialShipments = materialPurchaseShipmentRepository.findByReceiptItem_IdIn(receiptItemIds);
            for (var ms : materialShipments) {
                if (ms.getReceiptItem() != null && ms.getCustomsUnitPrice() != null) {
                    customsUnitPriceMap.put(ms.getReceiptItem().getId(), ms.getCustomsUnitPrice());
                }
            }
        }
        // 按公司+币种分组存储（支持多币种）
        Map<Long, Map<String, List<BulkMaterialCost>>> byCompanyAndCurrency = materialCosts.stream()
            .filter(mc -> mc.getCompany() != null && mc.getCurrency() != null)
            .collect(Collectors.groupingBy(
                mc -> mc.getCompany().getId(),
                Collectors.groupingBy(BulkMaterialCost::getCurrency)));

        for (var companyEntry : byCompanyAndCurrency.entrySet()) {
            var company = materialCosts.stream()
                .filter(mc -> mc.getCompany() != null && mc.getCompany().getId().equals(companyEntry.getKey()))
                .findFirst()
                .map(BulkMaterialCost::getCompany)
                .orElse(null);
            if (company == null) continue;

            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();

            for (var currencyEntry : companyEntry.getValue().entrySet()) {
                var currency = currencyEntry.getKey();
                var items = currencyEntry.getValue();

                // 面料
                var fabricCosts = items.stream()
                    .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
                    .toList();

                if (!fabricCosts.isEmpty()) {
                    var totalFabricAmount = fabricCosts.stream()
                        .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    // 公式：物料报关金额 = Σ(customsUnitPrice × ledgerQty)
                    var totalCustomsAmount = fabricCosts.stream()
                        .filter(mc -> mc.getReceiptItem() != null && mc.getLedgerQty() != null)
                        .map(mc -> {
                            var customsUnitPrice = customsUnitPriceMap.get(mc.getReceiptItem().getId());
                            if (customsUnitPrice != null) {
                                return customsUnitPrice.multiply(mc.getLedgerQty());
                            }
                            return BigDecimal.ZERO;
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    if (totalFabricAmount.compareTo(BigDecimal.ZERO) > 0) {
                        var taxRate = fabricCosts.stream()
                            .filter(mc -> mc.getTaxRate() != null)
                            .findFirst()
                            .map(BulkMaterialCost::getTaxRate)
                            .orElse(BigDecimal.ZERO);

                        BigDecimal totalFabricAmountUsd = calculateAmountUsd(totalFabricAmount, currency, taxRate, rate);
                        BigDecimal amountRmbWithoutTax = calculateRmbWithoutTax(totalFabricAmount, currency, taxRate);
                        BigDecimal amountRmbWithTax = calculateRmbWithTax(totalFabricAmount, currency);

                        var cost = new BulkShipmentCompanyCost();
                        cost.setShipment(shipment);
                        cost.setCompany(company);
                        cost.setCompanyName(companyName);
                        cost.setIsOverseas(company.getIsOverseas());
                        cost.setCostType(BulkShipmentCompanyCost.CostType.FABRIC);
                        cost.setGoodType(DeliveryGoodType.BULK);
                        cost.setAmount(totalFabricAmount);
                        cost.setAmountUsd(totalFabricAmountUsd);
                        cost.setAmountRmbWithoutTax(amountRmbWithoutTax);
                        cost.setAmountRmbWithTax(amountRmbWithTax);
                        cost.setCurrency(currency);
                        
                        // 规则：买方从订舱获取，买方唯一不分摊
                        cost.setBuyerId(buyerId);
                        cost.setBuyerName(buyerName);
                        
                        cost.setCustomsAmount(totalCustomsAmount);
                        // 公式：利润金额(USD) = 报关金额 - 成本金额
                        // 公式：利润率(%) = 利润金额 ÷ 报关金额 × 100
                        cost.setProfitAmount(totalCustomsAmount.subtract(totalFabricAmountUsd));
                        cost.setProfitRate(calculateProfitRate(totalCustomsAmount.subtract(totalFabricAmountUsd), totalCustomsAmount));
                        
                        companyCostRepository.save(cost);
                    }
                }

                // 辅料
                var accessoryCosts = items.stream()
                    .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
                    .toList();

                if (!accessoryCosts.isEmpty()) {
                    var totalAccessoryAmount = accessoryCosts.stream()
                        .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    // 公式：物料报关金额 = Σ(customsUnitPrice × ledgerQty)
                    var totalCustomsAmount = accessoryCosts.stream()
                        .filter(mc -> mc.getReceiptItem() != null && mc.getLedgerQty() != null)
                        .map(mc -> {
                            var customsUnitPrice = customsUnitPriceMap.get(mc.getReceiptItem().getId());
                            if (customsUnitPrice != null) {
                                return customsUnitPrice.multiply(mc.getLedgerQty());
                            }
                            return BigDecimal.ZERO;
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    if (totalAccessoryAmount.compareTo(BigDecimal.ZERO) > 0) {
                        var taxRate = accessoryCosts.stream()
                            .filter(mc -> mc.getTaxRate() != null)
                            .findFirst()
                            .map(BulkMaterialCost::getTaxRate)
                            .orElse(BigDecimal.ZERO);

                        BigDecimal totalAccessoryAmountUsd = calculateAmountUsd(totalAccessoryAmount, currency, taxRate, rate);
                        BigDecimal amountRmbWithoutTax = calculateRmbWithoutTax(totalAccessoryAmount, currency, taxRate);
                        BigDecimal amountRmbWithTax = calculateRmbWithTax(totalAccessoryAmount, currency);

                        var cost = new BulkShipmentCompanyCost();
                        cost.setShipment(shipment);
                        cost.setCompany(company);
                        cost.setCompanyName(companyName);
                        cost.setIsOverseas(company.getIsOverseas());
                        cost.setCostType(BulkShipmentCompanyCost.CostType.ACCESSORY);
                        cost.setGoodType(DeliveryGoodType.BULK);
                        cost.setAmount(totalAccessoryAmount);
                        cost.setAmountUsd(totalAccessoryAmountUsd);
                        cost.setAmountRmbWithoutTax(amountRmbWithoutTax);
                        cost.setAmountRmbWithTax(amountRmbWithTax);
                        cost.setCurrency(currency);
                        
                        // 规则：买方从订舱获取，买方唯一不分摊
                        cost.setBuyerId(buyerId);
                        cost.setBuyerName(buyerName);
                        
                        cost.setCustomsAmount(totalCustomsAmount);
                        // 公式：利润金额(USD) = 报关金额 - 成本金额
                        // 公式：利润率(%) = 利润金额 ÷ 报关金额 × 100
                        cost.setProfitAmount(totalCustomsAmount.subtract(totalAccessoryAmountUsd));
                        cost.setProfitRate(calculateProfitRate(totalCustomsAmount.subtract(totalAccessoryAmountUsd), totalCustomsAmount));
                        
                        companyCostRepository.save(cost);
                    }
                }
            }
        }

        // 规则：加工费存在才生成费用明细
        if (shipment.getSettlementCompany() != null && shipment.getProcessingCost() != null) {
            var company = shipment.getSettlementCompany();
            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();
            var currency = shipment.getProductionSchedule() != null
                ? shipment.getProductionSchedule().getCurrency() : null;
            var processingTaxRate = shipment.getProductionSchedule() != null
                && shipment.getProductionSchedule().getContract() != null
                ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
            var amount = shipment.getProcessingCost();
            // 规则：人民币扣税转USD，非人民币直接转USD
            BigDecimal amountUsd = calculateAmountUsd(amount, currency, processingTaxRate, rate);
            BigDecimal amountRmbWithoutTax = calculateRmbWithoutTax(amount, currency, processingTaxRate);
            BigDecimal amountRmbWithTax = calculateRmbWithTax(amount, currency);

            // 规则：成衣利润仅对PROCESSING类型计算
            // 公式：成衣报关金额 = 成衣报关单价 × shipQuantity
            BigDecimal customsAmount = BigDecimal.ZERO;
            if (shipment.getCustomsUnitPrice() != null && shipment.getShipQuantity() != null && shipment.getShipQuantity() > 0) {
                customsAmount = shipment.getCustomsUnitPrice().multiply(BigDecimal.valueOf(shipment.getShipQuantity()));
            }
            
            // 公式：FOB金额(USD) = 物料成本(USD) + 加工成本(USD)
            var materialCostUsd = shipment.getMaterialCostUsd() != null ? shipment.getMaterialCostUsd() : BigDecimal.ZERO;
            var fobAmountUsd = materialCostUsd.add(amountUsd);
            
            // 公式：成衣利润金额(USD) = 成衣报关金额 - FOB金额
            // 公式：成衣利润率(%) = 成衣利润金额 ÷ 成衣报关金额 × 100
            var profitAmount = customsAmount.subtract(fobAmountUsd);

            var cost = new BulkShipmentCompanyCost();
            cost.setShipment(shipment);
            cost.setCompany(company);
            cost.setCompanyName(companyName);
            cost.setIsOverseas(company.getIsOverseas());
            cost.setCostType(BulkShipmentCompanyCost.CostType.PROCESSING);
            cost.setGoodType(DeliveryGoodType.BULK);
            cost.setAmount(amount);
            cost.setAmountUsd(amountUsd);
            cost.setAmountRmbWithoutTax(amountRmbWithoutTax);
            cost.setAmountRmbWithTax(amountRmbWithTax);
            cost.setCurrency(currency);
            
            // 规则：买方从订舱获取，买方唯一不分摊
            cost.setBuyerId(buyerId);
            cost.setBuyerName(buyerName);
            
            cost.setCustomsAmount(customsAmount);
            cost.setProfitAmount(profitAmount);
            cost.setProfitRate(calculateProfitRate(profitAmount, customsAmount));
            
            companyCostRepository.save(cost);
        }

        // 大货船务费按 payer + feeTypeCate + currency 分组存储
        Map<Long, Map<String, Map<String, List<BulkShipmentCostDetail>>>> shippingByPayerCateCurrency = shippingDetails.stream()
            .filter(d -> d.getPayer() != null && d.getFeeTypeCate() != null && d.getCurrency() != null)
            .collect(Collectors.groupingBy(
                BulkShipmentCostDetail::getPayerId,
                Collectors.groupingBy(
                    BulkShipmentCostDetail::getFeeTypeCate,
                    Collectors.groupingBy(BulkShipmentCostDetail::getCurrency))));

        for (var payerEntry : shippingByPayerCateCurrency.entrySet()) {
            var payerId = payerEntry.getKey();

            var payer = shippingDetails.stream()
                .filter(d -> d.getPayer() != null && d.getPayer().getId().equals(payerId))
                .findFirst()
                .map(BulkShipmentCostDetail::getPayer)
                .orElse(null);
            if (payer == null) continue;

            var payerName = payer.getShortName() != null ? payer.getShortName() : payer.getName();

            for (var cateEntry : payerEntry.getValue().entrySet()) {
                var feeTypeCateStr = cateEntry.getKey();
                var feeTypeCate = FeeTypeCate.valueOf(feeTypeCateStr);

                for (var currencyEntry : cateEntry.getValue().entrySet()) {
                    var currency = currencyEntry.getKey();
                    var details = currencyEntry.getValue();

                    var originalAmount = details.stream()
                        .map(d -> d.getShippingCostOriginal() != null ? d.getShippingCostOriginal() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    var amountUsd = details.stream()
                        .map(d -> d.getShippingCostUsd() != null ? d.getShippingCostUsd() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    if (originalAmount.compareTo(BigDecimal.ZERO) == 0 && amountUsd.compareTo(BigDecimal.ZERO) == 0) continue;

                    var cost = new BulkShipmentCompanyCost();
                    cost.setShipment(shipment);
                    cost.setCompany(payer);
                    cost.setCompanyName(payerName);
                    cost.setIsOverseas(payer.getIsOverseas());
                    cost.setCostType(BulkShipmentCompanyCost.CostType.SHIPPING);
                    cost.setFeeTypeCate(feeTypeCate);
                    cost.setGoodType(DeliveryGoodType.BULK);
                    cost.setAmount(originalAmount);
                    cost.setAmountUsd(amountUsd);
                    
                    if (Currency.isRmb(currency)) {
                        cost.setAmountRmbWithoutTax(originalAmount);
                        cost.setAmountRmbWithTax(originalAmount);
                    } else {
                        cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
                        cost.setAmountRmbWithTax(BigDecimal.ZERO);
                    }
                    
                    cost.setCurrency(currency);
                    companyCostRepository.save(cost);
                }
            }
        }

        // 物料出运船务费按 payer + feeTypeCate + currency 分组存储
        if (freightCosts != null && !freightCosts.isEmpty()) {
            Map<Long, Map<FeeTypeCate, Map<String, List<BulkMaterialCostFreight>>>> freightByPayerCateCurrency = freightCosts.stream()
                .filter(f -> f.getPayer() != null && f.getFeeTypeCate() != null && f.getCurrency() != null)
                .collect(Collectors.groupingBy(
                    BulkMaterialCostFreight::getPayerId,
                    Collectors.groupingBy(
                        BulkMaterialCostFreight::getFeeTypeCate,
                        Collectors.groupingBy(BulkMaterialCostFreight::getCurrency))));

            for (var payerEntry : freightByPayerCateCurrency.entrySet()) {
                var payerId = payerEntry.getKey();

                var payer = freightCosts.stream()
                    .filter(f -> f.getPayer() != null && f.getPayer().getId().equals(payerId))
                    .findFirst()
                    .map(BulkMaterialCostFreight::getPayer)
                    .orElse(null);
                if (payer == null) continue;

                var payerName = payer.getShortName() != null ? payer.getShortName() : payer.getName();

                for (var cateEntry : payerEntry.getValue().entrySet()) {
                    var feeTypeCate = cateEntry.getKey();

                    for (var currencyEntry : cateEntry.getValue().entrySet()) {
                        var currency = currencyEntry.getKey();
                        var items = currencyEntry.getValue();

                        var originalAmount = items.stream()
                            .map(f -> f.getAllocatedAmountOriginal() != null ? f.getAllocatedAmountOriginal() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                        var amountUsd = items.stream()
                            .map(f -> f.getAllocatedAmountUsd() != null ? f.getAllocatedAmountUsd() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                        if (originalAmount.compareTo(BigDecimal.ZERO) == 0 && amountUsd.compareTo(BigDecimal.ZERO) == 0) continue;

                        var cost = new BulkShipmentCompanyCost();
                        cost.setShipment(shipment);
                        cost.setCompany(payer);
                        cost.setCompanyName(payerName);
                        cost.setIsOverseas(payer.getIsOverseas());
                        cost.setCostType(BulkShipmentCompanyCost.CostType.SHIPPING);
                        cost.setFeeTypeCate(feeTypeCate);
                        cost.setGoodType(DeliveryGoodType.MATERIAL);
                        cost.setAmount(originalAmount);
                        cost.setAmountUsd(amountUsd);
                        
                        if (Currency.isRmb(currency)) {
                            cost.setAmountRmbWithoutTax(originalAmount);
                            cost.setAmountRmbWithTax(originalAmount);
                        } else {
                            cost.setAmountRmbWithoutTax(BigDecimal.ZERO);
                            cost.setAmountRmbWithTax(BigDecimal.ZERO);
                        }
                        
                        cost.setCurrency(currency);
                        companyCostRepository.save(cost);
                    }
                }
            }
        }
    }

    private BigDecimal calculateAmountUsd(BigDecimal amount, String currency, BigDecimal taxRate, BigDecimal rate) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        if (Currency.USD.equals(currency)) {
            return amount;
        }

        if (Currency.isRmb(currency)) {
            BigDecimal amountWithoutTax;
            if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                amountWithoutTax = amount.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else {
                amountWithoutTax = amount;
            }
            return rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                ? amountWithoutTax.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        }

        return rate != null && rate.compareTo(BigDecimal.ZERO) > 0
            ? amount.divide(rate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    private BigDecimal calculateRmbWithoutTax(BigDecimal amount, String currency, BigDecimal taxRate) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        if (!Currency.isRmb(currency)) return BigDecimal.ZERO;

        if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            return amount.divide(divisor, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        return amount;
    }

    private BigDecimal calculateRmbWithTax(BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        if (!Currency.isRmb(currency)) return BigDecimal.ZERO;
        return amount;
    }

    // 公式：利润率(%) = 利润金额 ÷ 报关金额 × 100
    private BigDecimal calculateProfitRate(BigDecimal profitAmount, BigDecimal customsAmount) {
        if (customsAmount == null || customsAmount.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        return profitAmount.divide(customsAmount, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .setScale(2, RoundingMode.HALF_UP);
    }
}