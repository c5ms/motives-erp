package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.manager.contract.PurchaseOrderGenerator;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialProgress;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestCategory;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntryRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleStatus;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 采购业务协调器
 * 职责：封装采购单、采购计划、物料需求状态的核心业务逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final MaterialRequestRepository materialRequestRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderGenerator purchaseOrderGenerator;
    private final PurchaseScheduleRepository purchaseScheduleRepository;
    private final PurchaseOrderEntryRepository purchaseOrderEntryRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final BulkBomRepository bulkBomRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final VasBomItemRepository vasBomItemRepository;

    // ==================== 采购单 ====================

    /**
     * 生成合同文件（如果采购单已完成）
     * 1. 检查采购单是否已完成
     * 2. 生成合同文件并关联
     */
    public void generateContractIfPossible(PurchaseOrder order) {
        if (order.getCompany() == null) {
            return;
        }
        if (StrUtil.isBlank(order.getClauseContent())) {
            return;
        }
        try {
            var sysFile = purchaseOrderGenerator.generateContract(order);
            order.setContractFile(sysFile);
            purchaseOrderRepository.save(order);
        } catch (Exception e) {
            throw BusinessException.of("合同生成失败", e.getMessage());
        }
    }

    /**
     * 提交合同生效，联动物料需求和采购计划状态
     * 1. 更新合同状态为生效
     * 2. 同步关联计划与物料需求状态
     */
    public void submitOrder(PurchaseOrder order) {
        order.submit();
        purchaseOrderRepository.save(order);
        syncOrderSchedules(order);
    }

    /**
     * 撤销合同，联动回退物料需求和采购计划状态
     * 1. 更新合同状态为撤销
     * 2. 同步关联计划与物料需求状态
     */
    public void revokeOrder(PurchaseOrder contract) {
        contract.revoke();
        purchaseOrderRepository.save(contract);
        syncOrderSchedules(contract);
    }

    /**
     * 同步合同关联的采购计划与物料需求状态
     * 1. 更新计划的采购数量
     * 2. 整理计划数据
     * 3. 更新物料需求采购状态
     */
    private void syncOrderSchedules(PurchaseOrder order) {
        var purchaseSchedules = purchaseScheduleRepository.findByPurchaseOrder_Id(order.getId());
        for (PurchaseSchedule purchaseSchedule : purchaseSchedules) {
            var request = purchaseSchedule.getRequest();
            if (null != request) {
                var allPurchaseSchedules = purchaseScheduleRepository.findByRequestId(request.getId());
                request.updateQuantity(allPurchaseSchedules);
                materialRequestRepository.save(request);
            }
            purchaseSchedule.tidy();
            purchaseScheduleRepository.save(purchaseSchedule);
        }

        var affectedRequests = purchaseSchedules.stream()
            .map(PurchaseSchedule::getRequest)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        for (MaterialRequest request : affectedRequests) {
            if (isPurchaseCompleted(request)) {
                completePurchase(request);
            } else {
                pendingPurchase(request);
            }
        }
    }


    // 业务效果：
    // 场景	        需求量	采购量	            调拨量	旧结果	    新结果
    // 场景1	    1000	200（生效合同）	    0	    已采购 ❌	待采购 ✅
    // 场景2	    1000	1000（生效合同）	    0	    已采购 ✅	已采购 ✅
    // 场景3	    1000	500	                500	    待采购 ❌	已采购 ✅

    /**
     * 判断采购是否完成
     * <p>
     * 场景：采购计划变更时，判断物料需求是否采购完成
     * <br>
     * 流程：计算需求量 → 计算生效采购量 → 计算调拨量 → 判断是否完成
     * </p>
     */
    private boolean isPurchaseCompleted(MaterialRequest request) {
        var demandQty = request.getDemandQty();
        var transferQty = request.getTransferQty();

        // 规则：需求量 > 0 才判断采购完成
        if (demandQty == null || !NumberUtil.isGreater(demandQty, BigDecimal.ZERO)) {
            return false;
        }

        // 规则：只有合同生效的采购计划才计入完成数量
        var allPurchaseSchedules = purchaseScheduleRepository.findByRequestId(request.getId());
        var effectivePurchaseQty = allPurchaseSchedules.stream()
            .filter(p -> p.getStatus() == PurchaseScheduleStatus.CONTRACT_EFFECTIVE)
            .map(PurchaseSchedule::getEffectiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 公式：totalQty = effectivePurchaseQty + transferQty
        var totalQty = NumberUtil.add(
            effectivePurchaseQty,
            transferQty != null ? transferQty : BigDecimal.ZERO
        );

        // 规则：totalQty >= demandQty 视为采购完成
        return NumberUtil.isGreaterOrEqual(totalQty, demandQty);
    }

    /**
     * 删除合同及其关联关系
     * 1. 获取受影响的采购计划和物料需求（清理前）
     * 2. 清理采购计划的合同关联
     * 3. 同步物料需求状态（回退采购完成状态）
     * 4. 删除合同
     */
    public void deleteContract(PurchaseOrder contract) {
        var purchaseSchedules = purchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());

        var affectedRequests = purchaseSchedules.stream()
            .map(PurchaseSchedule::getRequest)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        purchaseSchedules.forEach(PurchaseSchedule::clearContract);
        purchaseScheduleRepository.saveAll(purchaseSchedules);

        for (MaterialRequest request : affectedRequests) {
            var allPurchaseSchedules = purchaseScheduleRepository.findByRequestId(request.getId());
            request.updateQuantity(allPurchaseSchedules);
            materialRequestRepository.save(request);

            if (isPurchaseCompleted(request)) {
                completePurchase(request);
            } else {
                pendingPurchase(request);
            }
        }

        purchaseOrderRepository.delete(contract);
    }

    /**
     * 将采购计划绑定到合同，生成明细并批量保存
     * 1. 校验新计划是否匹配合同
     * 2. 合并现有计划和新计划
     * 3. 绑定计划到合同（生成明细）
     * 4. 批量保存合同、明细、计划
     */
    public void bindSchedulesToContract(PurchaseOrder contract, List<Long> newScheduleIds) {
        var newSchedules = purchaseScheduleRepository.findAllById(newScheduleIds);

        // 规则：采购计划必须完全匹配合同属性才能绑定
        for (PurchaseSchedule schedule : newSchedules) {
            AssertionUtils.must(
                contract.isMatch(schedule),
                "采购计划物料：" + schedule.getMaterial().getInvoiceName() + "与合同不匹配，无法添加到合同"
            );
        }

        var allSchedules = purchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());
        allSchedules.addAll(newSchedules);

        contract.bindSchedules(allSchedules);

        purchaseOrderEntryRepository.saveAll(contract.getEntries());
        purchaseOrderRepository.save(contract);
        purchaseScheduleRepository.saveAll(allSchedules);

        generateContractIfPossible(contract);
    }

    /**
     * 从合同中移除采购计划，重算合同明细
     * 1. 获取受影响的物料需求（移除前）
     * 2. 清理计划的合同关联
     * 3. 重新绑定剩余计划
     * 4. 同步物料需求状态
     */
    public void removeScheduleFromContract(PurchaseOrder contract, PurchaseSchedule purchaseSchedule) {
        var affectedRequest = purchaseSchedule.getRequest();

        var allSchedules = purchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());

        for (var schedule : allSchedules) {
            schedule.setPurchaseOrderEntry(null);
            if (schedule.hasTheSameId(purchaseSchedule)) {
                schedule.clearContract();
            }
        }
        purchaseScheduleRepository.saveAll(allSchedules);
        purchaseScheduleRepository.flush();

        var remainingSchedules = purchaseScheduleRepository.findByPurchaseOrder_Id(contract.getId());

        contract.bindSchedules(remainingSchedules);
        purchaseOrderEntryRepository.saveAll(contract.getEntries());
        purchaseOrderRepository.saveAndFlush(contract);

        if (affectedRequest != null) {
            var allPurchaseSchedules = purchaseScheduleRepository.findByRequestId(affectedRequest.getId());
            affectedRequest.updateQuantity(allPurchaseSchedules);
            materialRequestRepository.save(affectedRequest);

            if (isPurchaseCompleted(affectedRequest)) {
                completePurchase(affectedRequest);
            } else {
                pendingPurchase(affectedRequest);
            }
        }

        generateContractIfPossible(contract);
    }

    /**
     * 刷新合同收货汇总数据（N+1 优化：一次查询 + 内存关联）
     * 1. 查询合同明细和收货明细
     * 2. 内存中关联明细与收货数据
     * 3. 批量更新明细汇总值
     */
    public void refreshContractReceiptTotals(PurchaseOrder contract) {
        var entries = purchaseOrderEntryRepository.findByPurchaseOrder_Id(contract.getId());
        var statuses = List.of(MaterialReceiptStatus.DRAFT, MaterialReceiptStatus.CANCELED, MaterialReceiptStatus.EFFECTIVE);
        var items = materialBatchRepository.findByOrderIdAndReceiptStatusIn(contract.getId(), statuses);

        for (var entry : entries) {
            var entryItems = items.stream()
                .filter(item -> item.getPurchaseOrderEntry().hasTheSameId(entry))
                .toList();
            entry.update(entryItems);
        }
        purchaseOrderEntryRepository.saveAll(entries);
    }

    // ==================== 采购计划 ====================

    /**
     * 创建采购计划并同步物料需求
     * <p>
     * 场景：创建采购计划时，同步物料需求数量
     * <br>
     * 流程：校验物料需求有效 → 保存采购计划 → 更新物料需求数量
     * </p>
     */
    public void createSchedule(PurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();
        // 规则：物料需求有效才允许创建采购计划
        if (!request.isEffective()) {
            throw BusinessException.of("物料采购需求已作废，不允许创建采购计划");
        }
        purchaseScheduleRepository.save(purchaseSchedule);
        var allPurchaseSchedules = purchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);
    }

    /**
     * 删除采购计划并同步物料需求
     * <p>
     * 场景：删除采购计划时，同步物料需求数量和状态
     * <br>
     * 流程：删除采购计划 → 更新物料需求数量 → 清理无效需求 → 同步采购完成状态
     * </p>
     */
    public void deleteSchedule(PurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();

        purchaseScheduleRepository.delete(purchaseSchedule);

        var allPurchaseSchedules = purchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);

        // 规则：需求为空时，已采购清空明细保留记录，未采购直接删除
        if (request.isEmpty()) {
            if (!request.isNew()) {
                if (request.hasPurchaseAny()) {
                    request.clear();
                    materialRequestRepository.save(request);
                } else {
                    materialRequestRepository.delete(request);
                    return;
                }
            }
        }

        if (isPurchaseCompleted(request)) {
            completePurchase(request);
        } else {
            pendingPurchase(request);
        }
    }

    // ==================== 采购进度刷新 ====================

    /**
     * 刷新大货 BOM 的采购进度统计
     * <p>
     * 场景：物料需求计算完成、采购计划变更时，更新采购进度显示
     * <br>
     * 公式：demandQty = 物料需求条数，completedQty = 已采购条数
     * </p>
     */
    public void refreshBulkBomPurchaseProgress(BulkBom bulkBom) {
        List<MaterialRequest> requests = materialRequestRepository.findByBulkBom_Id(bulkBom.getId());
        long demandCount = requests.size();
        long completedCount = requests.stream().filter(MaterialRequest::getIsPurchased).count();
        bulkBom.setDemandQty(BigDecimal.valueOf(demandCount));
        bulkBom.setCompletedQty(BigDecimal.valueOf(completedCount));
        bulkBomRepository.save(bulkBom);
    }

    // ==================== 物料需求状态 ====================

    /**
     * 标记物料需求采购完成，联动更新大货物料/BOM 进度
     * <p>
     * 场景：采购完成时，更新物料需求状态和大货物料进度
     * <br>
     * 流程：更新需求状态 → 检查大货物料进度 → 更新大货 BOM 采购进度
     * </p>
     */
    private void completePurchase(MaterialRequest request) {
        request.completePurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            // 规则：大货物料所有需求采购完成才标记完成
            var hasUnCompleted = materialRequestRepository.existsByBulkMaterial_IdAndIsPurchased(
                request.getBulkMaterial().getId(), false);
            if (!hasUnCompleted) {
                var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
                bomMaterial.setProgress(BulkMaterialProgress.COMPLETED);
                bulkMaterialRepository.save(bomMaterial);
            }
        }
        if (request.getBulkBom() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBom());
        }
        if (request.getVasBom() != null) {
            refreshVasBomPurchaseProgress(request);
        }
    }

    /**
     * 标记物料需求采购待定，联动更新大货物料/BOM 进度
     * <p>
     * 场景：采购未完成时，更新物料需求状态和大货物料进度
     * <br>
     * 流程：更新需求状态 → 根据采购计划数量更新大货物料进度 → 更新大货 BOM 采购进度
     * </p>
     */
    private void pendingPurchase(MaterialRequest request) {
        request.pendingPurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
            var purchaseCount = purchaseScheduleRepository.countByBulkMaterial_Id(bomMaterial.getId());
            // 规则：有采购计划标记进行中，无采购计划标记待定
            if (purchaseCount > 0) {
                bomMaterial.setProgress(BulkMaterialProgress.ONGOING);
            } else {
                bomMaterial.setProgress(BulkMaterialProgress.PENDING);
            }
            bulkMaterialRepository.save(bomMaterial);
        }
        if (request.getBulkBom() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBom());
        }
        if (request.getCategory() == MaterialRequestCategory.VAS) {
            refreshVasBomPurchaseProgress(request);
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 刷新 VAS BOM 的采购进度（按需求比例分配采购数量）
     */
    private void refreshVasBomPurchaseProgress(MaterialRequest request) {
        var totalPurchaseQty = request.getPurchaseQty();
        var totalTransferQty = request.getTransferQty();
        var totalQty = NumberUtil.add(
            totalPurchaseQty != null ? totalPurchaseQty : BigDecimal.ZERO,
            totalTransferQty != null ? totalTransferQty : BigDecimal.ZERO
        );

        var totalDemandQty = request.getItems().stream()
            .map(item -> item.getDemandQty() != null ? item.getDemandQty() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (var item : request.getItems()) {
            var vasBomItem = item.getVasBomItem();
            if (vasBomItem != null && NumberUtil.isGreater(totalDemandQty, BigDecimal.ZERO)) {
                var proportion = NumberUtil.div(item.getDemandQty(), totalDemandQty);
                var allocatedQty = NumberUtil.mul(totalQty, proportion);
                vasBomItem.updatePurchasedQty(allocatedQty);
                vasBomItemRepository.save(vasBomItem);
            }
        }
    }
}
