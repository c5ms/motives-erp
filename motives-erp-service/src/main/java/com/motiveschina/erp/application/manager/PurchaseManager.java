package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialProgress;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBomRepository;
import com.motiveschina.erp.application.manager.contract.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntryRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestCategory;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 采购业务协调器
 * 职责：封装采购合同、采购计划、物料需求状态的核心业务逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseManager {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractGenerator materialPurchaseContractGenerator;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final BulkBomRepository bulkBomRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final VasBomRepository vasBomRepository;
    private final VasBomItemRepository vasBomItemRepository;

    // ==================== 采购合同 ====================

    /**
     * 生成合同文件（如果合同已完成）
     * 1. 检查合同是否已完成
     * 2. 生成合同文件并关联
     */
    public void generateContractFileIfPossible(MaterialPurchaseContract contract) {
        if (contract.getCompany() == null) {
            return;
        }
        if (StrUtil.isBlank(contract.getClauseContent())) {
            return;
        }
        try {
            var sysFile = materialPurchaseContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
            materialPurchaseContractRepository.save(contract);
        } catch (Exception e) {
            throw BusinessException.of("合同生成失败", e.getMessage());
        }
    }

    /**
     * 提交合同生效，联动物料需求和采购计划状态
     * 1. 更新合同状态为生效
     * 2. 同步关联计划与物料需求状态
     */
    public void submitContract(MaterialPurchaseContract contract) {
        contract.submit();
        materialPurchaseContractRepository.save(contract);
        syncContractSchedules(contract);
    }

    /**
     * 撤销合同，联动回退物料需求和采购计划状态
     * 1. 更新合同状态为撤销
     * 2. 同步关联计划与物料需求状态
     */
    public void revokeContract(MaterialPurchaseContract contract) {
        contract.revoke();
        materialPurchaseContractRepository.save(contract);
        syncContractSchedules(contract);
    }

    /**
     * 同步合同关联的采购计划与物料需求状态
     * 1. 更新计划的采购数量
     * 2. 整理计划数据
     * 3. 更新物料需求采购状态
     */
    private void syncContractSchedules(MaterialPurchaseContract contract) {
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        for (MaterialPurchaseSchedule purchaseSchedule : purchaseSchedules) {
            var request = purchaseSchedule.getRequest();
            var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
            request.updateQuantity(allPurchaseSchedules);
            materialRequestRepository.save(request);
            purchaseSchedule.tidy();
            materialPurchaseScheduleRepository.save(purchaseSchedule);
        }

        var affectedRequests = purchaseSchedules.stream()
            .map(MaterialPurchaseSchedule::getRequest)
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

    /**
     * 业务效果：
     * 场景	    需求量	采购量	            调拨量	旧结果	    新结果
     * 场景1	    1000	200（生效合同）	    0	    已采购 ❌	待采购 ✅
     * 场景2	    1000	1000（生效合同）	    0	    已采购 ✅	已采购 ✅
     * 场景3	    1000	500	                500	    待采购 ❌	已采购 ✅
     */
    /**
     * 判断采购是否完成
     * <p>
     * 只有合同生效的采购计划才计入完成数量
     * </p>
     */
    private boolean isPurchaseCompleted(MaterialRequest request) {
        var demandQty = request.getQuantity().getDemandQty();
        var transferQty = request.getQuantity().getTransferQty();

        if (demandQty == null || !NumberUtil.isGreater(demandQty, BigDecimal.ZERO)) {
            return false;
        }

        // 只计算合同生效的采购计划数量
        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        var effectivePurchaseQty = allPurchaseSchedules.stream()
            .filter(p -> p.getStatus() == MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE)
            .map(MaterialPurchaseSchedule::getEffectiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var totalQty = NumberUtil.add(
            effectivePurchaseQty,
            transferQty != null ? transferQty : BigDecimal.ZERO
        );

        return NumberUtil.isGreaterOrEqual(totalQty, demandQty);
    }

    /**
     * 删除合同及其关联关系
     * 1. 获取受影响的采购计划和物料需求（清理前）
     * 2. 清理采购计划的合同关联
     * 3. 同步物料需求状态（回退采购完成状态）
     * 4. 删除合同
     */
    public void deleteContract(MaterialPurchaseContract contract) {
        var purchaseSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());

        var affectedRequests = purchaseSchedules.stream()
            .map(MaterialPurchaseSchedule::getRequest)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        purchaseSchedules.forEach(MaterialPurchaseSchedule::clearContract);
        materialPurchaseScheduleRepository.saveAll(purchaseSchedules);

        for (MaterialRequest request : affectedRequests) {
            var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
            request.updateQuantity(allPurchaseSchedules);
            materialRequestRepository.save(request);

            if (isPurchaseCompleted(request)) {
                completePurchase(request);
            } else {
                pendingPurchase(request);
            }
        }

        materialPurchaseContractRepository.delete(contract);
    }

    /**
     * 将采购计划绑定到合同，生成明细并批量保存
     * 1. 筛选匹配的新计划
     * 2. 合并现有计划和新计划
     * 3. 绑定计划到合同（生成明细）
     * 4. 批量保存合同、明细、计划
     */
    public void bindSchedulesToContract(MaterialPurchaseContract contract, List<Long> newScheduleIds) {
        var newSchedules = materialPurchaseScheduleRepository.findAllById(newScheduleIds)
            .stream()
            .filter(contract::isMatch)
            .toList();

        var allSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());
        allSchedules.addAll(newSchedules);

        contract.bindSchedules(allSchedules);

        materialPurchaseContractEntryRepository.saveAll(contract.getEntries());
        materialPurchaseContractRepository.save(contract);
        materialPurchaseScheduleRepository.saveAll(allSchedules);

        generateContractFileIfPossible(contract);
    }

    /**
     * 从合同中移除采购计划，重算合同明细
     * 1. 获取受影响的物料需求（移除前）
     * 2. 清理计划的合同关联
     * 3. 重新绑定剩余计划
     * 4. 同步物料需求状态
     */
    public void removeScheduleFromContract(MaterialPurchaseContract contract, MaterialPurchaseSchedule purchaseSchedule) {
        var affectedRequest = purchaseSchedule.getRequest();

        var allSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());

        for (var schedule : allSchedules) {
            schedule.setContractEntry(null);
            if (schedule.hasTheSameId(purchaseSchedule)) {
                schedule.clearContract();
            }
        }
        materialPurchaseScheduleRepository.saveAll(allSchedules);
        materialPurchaseScheduleRepository.flush();

        var remainingSchedules = materialPurchaseScheduleRepository.findByContractId(contract.getId());

        contract.bindSchedules(remainingSchedules);
        materialPurchaseContractEntryRepository.saveAll(contract.getEntries());
        materialPurchaseContractRepository.saveAndFlush(contract);

        if (affectedRequest != null) {
            var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(affectedRequest.getId());
            affectedRequest.updateQuantity(allPurchaseSchedules);
            materialRequestRepository.save(affectedRequest);

            if (isPurchaseCompleted(affectedRequest)) {
                completePurchase(affectedRequest);
            } else {
                pendingPurchase(affectedRequest);
            }
        }

        generateContractFileIfPossible(contract);
    }

    /**
     * 刷新合同收货汇总数据（N+1 优化：一次查询 + 内存关联）
     * 1. 查询合同明细和收货明细
     * 2. 内存中关联明细与收货数据
     * 3. 批量更新明细汇总值
     */
    public void refreshContractReceiptTotals(MaterialPurchaseContract contract) {
        var entries = materialPurchaseContractEntryRepository.findByContractId(contract.getId());
        var statuses = List.of(MaterialPurchaseReceiptStatus.DRAFT, MaterialPurchaseReceiptStatus.CANCELED, MaterialPurchaseReceiptStatus.EFFECTIVE);
        var items = materialPurchaseReceiptItemRepository.findByContractIdAndReceiptStatusIn(contract.getId(), statuses);

        for (var entry : entries) {
            var entryItems = items.stream()
                .filter(item -> item.getContractEntry().hasTheSameId(entry))
                .toList();
            entry.update(entryItems);
        }
        materialPurchaseContractEntryRepository.saveAll(entries);
    }

    // ==================== 采购计划 ====================

    /**
     * 创建采购计划并同步物料需求
     * 1. 校验物料需求是否有效
     * 2. 保存采购计划
     * 3. 更新物料需求数量
     */
    public void createSchedule(MaterialPurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();
        if (!request.isEffective()) {
            throw BusinessException.of("物料采购需求已作废，不允许创建采购计划");
        }
        materialPurchaseScheduleRepository.save(purchaseSchedule);
        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);
    }

    /**
     * 删除采购计划并同步物料需求
     * 1. 删除采购计划
     * 2. 更新物料需求数量
     * 3. 清理无效的物料需求
     * 4. 同步采购完成状态
     */
    public void deleteSchedule(MaterialPurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();

        materialPurchaseScheduleRepository.delete(purchaseSchedule);

        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);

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

    // ==================== 物料需求状态 ====================

    /**
     * 标记物料需求采购完成，联动更新大货物料/BOM 进度
     * 1. 更新需求状态为采购完成
     * 2. 检查并更新大货物料进度
     * 3. 更新大货 BOM 采购进度
     */
    private void completePurchase(MaterialRequest request) {
        request.completePurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var hasUnCompleted = materialRequestRepository.existsByBulkMaterial_IdAndIsCompleted(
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
     * 1. 更新需求状态为采购待定
     * 2. 根据采购计划数量更新大货物料进度
     * 3. 更新大货 BOM 采购进度
     */
    private void pendingPurchase(MaterialRequest request) {
        request.pendingPurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
            var purchaseCount = materialPurchaseScheduleRepository.countByBulkMaterial_Id(bomMaterial.getId());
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
     * 刷新大货 BOM 的采购进度统计
     */
    private void refreshBulkBomPurchaseProgress(BulkBom bulkBom) {
        List<MaterialRequest> requests = materialRequestRepository.findByBulkBom_Id(bulkBom.getId());
        long demandCount = requests.size();
        long completedCount = requests.stream().filter(MaterialRequest::getIsCompleted).count();
        bulkBom.setDemandQty(BigDecimal.valueOf(demandCount));
        bulkBom.setCompletedQty(BigDecimal.valueOf(completedCount));
        bulkBomRepository.save(bulkBom);
    }

    /**
     * 刷新 VAS BOM 的采购进度（按需求比例分配采购数量）
     */
    private void refreshVasBomPurchaseProgress(MaterialRequest request) {
        var totalPurchaseQty = request.getQuantity().getPurchaseQty();
        var totalTransferQty = request.getQuantity().getTransferQty();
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
