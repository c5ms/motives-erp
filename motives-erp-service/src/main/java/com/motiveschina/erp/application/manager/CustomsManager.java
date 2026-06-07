package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipment;
import com.motiveschina.erp.domain.shipment.exp.MaterialShipmentRepository;
import com.motiveschina.erp.domain.shipment.imp.MaterialBondedRepository;
import com.motiveschina.erp.domain.shipment.singwindow.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 关务管理器
 * 职责：手册用量幂等重算（基于已完成单据 SUM，不依赖累加/减法）
 */
@Component
@RequiredArgsConstructor
public class CustomsManager {

    private final MaterialBondedRepository materialBondedRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialShipmentRepository materialShipmentRepository;

    // ==================== 幂等重算入口 ====================

    /**
     * 重算手册全部用量
     * <p>
     * 事件：ExportOrder/ImportOrder 完成或撤销后调用
     * <br>
     * 流程：从所有已完成单据 SUM 重算 → 写入手册实体
     * <br>
     * 幂等：多次调用结果不变，不区分 complete/revoke
     * </p>
     */
    public void recalculateHandbookUsage(SasNptsEmlHead handbook) {
        if (handbook == null || handbook.getId() == null) return;

        Long handbookId = handbook.getId();

        // 1. 重算料件已进口数量
        // 公式：impQty = SUM(已完成进口单中指向本手册项号的保税数量)
        Map<Integer, BigDecimal> impQtyByGdsSeqNo = loadImpQtyMap(handbookId);
        for (SasNptsEmlImg img : CollUtil.emptyIfNull(handbook.getSasNptsEmlImgs())) {
            if (img == null || img.getGdsSeqNo() == null) continue;
            BigDecimal impQty = impQtyByGdsSeqNo.getOrDefault(img.getGdsSeqNo(), BigDecimal.ZERO);
            img.setImpQty(impQty);
            // 公式：可进口数量 = 备案数量 - 已进口数量
            if (img.getDclQty() != null) {
                img.setTheorRemainImpQty(img.getDclQty().subtract(impQty));
            }
        }

        // 2. 重算成品已出口数量
        // 公式：expQty = SUM(已完成出口单中指向本手册项号的走货数量)
        Map<Integer, Integer> expQtyByGdsSeqNo = loadExpQtyMap(handbookId);
        for (SasNptsEmlExg exg : CollUtil.emptyIfNull(handbook.getSasNptsEmlExgs())) {
            if (exg == null || exg.getGdsSeqNo() == null) continue;
            Integer expQty = expQtyByGdsSeqNo.getOrDefault(exg.getGdsSeqNo(), 0);
            exg.setExpQty(BigDecimal.valueOf(expQty));
            // 公式：可出口数量 = 备案数量 - 已出口数量
            if (exg.getDclQty() != null) {
                exg.setTheorRemainExpQty(exg.getDclQty().subtract(BigDecimal.valueOf(expQty)));
            }
        }

        // 3. 重算料件已消耗数量
        // 公式：expConsumeQty = SUM(已完成出口单的走货数量 × 对应单耗)
        Map<Integer, BigDecimal> consumeByImgGdsSeqNo = loadExpConsumeQtyMap(handbook);
        for (SasNptsEmlImg img : CollUtil.emptyIfNull(handbook.getSasNptsEmlImgs())) {
            if (img == null || img.getGdsSeqNo() == null) continue;
            BigDecimal expConsumeQty = consumeByImgGdsSeqNo.getOrDefault(img.getGdsSeqNo(), BigDecimal.ZERO);
            img.setExpConsumeQty(expConsumeQty);
            // 公式：可消耗数量 = 备案数量 - 已消耗数量
            if (img.getDclQty() != null) {
                img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(expConsumeQty));
            }
        }
    }

    // ==================== SUM 数据加载 ====================

    /**
     * 公式：impQtyMap[项号] = SUM(已完成进口单的保税数量)
     */
    private Map<Integer, BigDecimal> loadImpQtyMap(Long handbookId) {
        List<Object[]> rows = materialBondedRepository.sumBondedQtyGroupByEmlImgNo(handbookId);
        Map<Integer, BigDecimal> map = new HashMap<>();
        for (Object[] row : rows) {
            Integer emlImgNo = (Integer) row[0];
            BigDecimal sumQty = (BigDecimal) row[1];
            if (emlImgNo != null && sumQty != null) {
                map.put(emlImgNo, sumQty);
            }
        }
        return map;
    }

    /**
     * 公式：expQtyMap[项号] = SUM(已完成出口单的走货数量)
     */
    private Map<Integer, Integer> loadExpQtyMap(Long handbookId) {
        List<Object[]> rows = bulkShipmentRepository.sumShipQuantityGroupByEmlItemNo(handbookId);
        Map<Integer, Integer> map = new HashMap<>();
        for (Object[] row : rows) {
            Integer emlItemNo = (Integer) row[0];
            Long sumQty = ((Number) row[1]).longValue();
            if (emlItemNo != null) {
                map.put(emlItemNo, sumQty.intValue());
            }
        }
        return map;
    }

    /**
     * 公式：expConsumeQtyMap[料件序号] = SUM(已完成出口单走货 × 单耗) + SUM(已完成料件复出运数量)
     */
    private Map<Integer, BigDecimal> loadExpConsumeQtyMap(SasNptsEmlHead handbook) {
        Map<Integer, BigDecimal> map = new HashMap<>();
        if (handbook.getId() == null) return map;

        // 3a. 成品消耗：SUM(已完成出口单中每票走货数量 × 该成品项号对应单耗)
        List<BulkShipment> completedShipments = bulkShipmentRepository.findCompletedByEmlHead(handbook.getId());
        if (!completedShipments.isEmpty()) {
            List<SasNptsEmlConsume> consumes = CollUtil.emptyIfNull(handbook.getSasNptsEmlConsumes());
            if (!consumes.isEmpty()) {
                for (BulkShipment shipment : completedShipments) {
                    Integer emlItemNo = shipment.getEmlItemNo();
                    Integer shipQty = shipment.getShipQuantity();
                    if (emlItemNo == null || shipQty == null || shipQty == 0) continue;

                    for (SasNptsEmlConsume consume : consumes) {
                        if (!emlItemNo.equals(consume.getEndprdSeqNo())) continue;
                        if (consume.getMtpckSeqNo() == null || consume.getMtpckUcnsQty() == null) continue;

                        // 公式：消耗数量 = 单耗 × 走货数量（四舍五入到2位小数）
                        BigDecimal consumeQty = NumberUtil.mul(consume.getMtpckUcnsQty(), BigDecimal.valueOf(shipQty));
                        consumeQty = NumberUtil.round(consumeQty, 2);

                        map.merge(consume.getMtpckSeqNo(), consumeQty, BigDecimal::add);
                    }
                }
            }
        }

        // 3b. 料件复出运：SUM(已完成出口单中料件出运的 exportQuantity)
        // 公式：消耗数量 = 复出运数量（料件本身即是消耗，无需 × 单耗）
        List<MaterialShipment> materialShipments = materialShipmentRepository
            .findCompletedMaterialImportShipmentsByEmlHead(handbook.getId());
        if (!materialShipments.isEmpty()) {
            for (MaterialShipment ms : materialShipments) {
                Integer emlItemNo = ms.getEmlItemNo();
                BigDecimal exportQty = ms.getExportQuantity();
                if (emlItemNo == null || exportQty == null || exportQty.compareTo(BigDecimal.ZERO) <= 0) continue;

                // 找到该手册料件（通过 gdsSeqNo）
                SasNptsEmlImg img = indexImgByGdsSeqNo(handbook).get(emlItemNo);
                if (img == null || img.getGdsSeqNo() == null) continue;

                map.merge(img.getGdsSeqNo(), exportQty, BigDecimal::add);
            }
        }

        return map;
    }

    // ==================== SasInvtHead 核注清单路径（料件出运保留） ====================

    /**
     * 统一入口：核注清单导入/删除时的手册用量同步
     * <p>
     * 分发规则：目前仅保留 EXPORT+MATERIAL（料件出运）
     * <br>
     * 成品出口(EXPORT+BULK) → 已由 ExportOrder 完成驱动替代
     * <br>
     * 料件进口(IMPORT+MATERIAL) → 已由 ImportOrder 完成驱动替代
     * </p>
     */
    public void applyUsageFromInvt(SasInvtHead head, boolean rollback) {
        if (head == null) return;
        List<SasInvtList> invtLists = CollUtil.emptyIfNull(head.getSasInvtLists());
        if (invtLists.isEmpty()) return;

        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;

        SasInvtHeadImpexpType mark = head.getImpexpMark();
        SasInvtHeadListType headListType = head.getMtpckEndprdMark();
        if (mark == null || headListType == null) return;

        if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.MATERIAL) {
            syncMaterialShipmentUsage(head, rollback);
        }
    }

    /**
     * 同步料件出运用量
     * <p>
     * 场景：核注清单为料件出口（EXPORT + MATERIAL）
     * </p>
     */
    private void syncMaterialShipmentUsage(SasInvtHead head, boolean rollback) {
        if (head == null) return;
        List<SasInvtList> invtLists = CollUtil.emptyIfNull(head.getSasInvtLists());
        if (invtLists.isEmpty()) return;

        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;

        Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
        if (imgBySeqNo.isEmpty()) return;

        for (SasInvtList item : invtLists) {
            if (item == null || item.getDclQty() == null) continue;
            Integer putrecSeqNo = item.getPutrecSeqNo();
            if (putrecSeqNo == null) continue;
            SasNptsEmlImg img = imgBySeqNo.get(putrecSeqNo);
            if (img == null || img.getDclQty() == null) continue;

            BigDecimal dclQty = item.getDclQty();
            BigDecimal updatedExpConsume = rollback
                ? NumberUtil.sub(NumberUtil.nullToZero(img.getExpConsumeQty()), dclQty)
                : NumberUtil.add(NumberUtil.nullToZero(img.getExpConsumeQty()), dclQty);
            img.setExpConsumeQty(updatedExpConsume);
            // 公式：可消耗数量 = 备案数量 - 已消耗数量
            img.setTheorRemainExpConsumeQty(NumberUtil.sub(img.getDclQty(), img.getExpConsumeQty()));
        }
    }

    // ==================== 私有辅助方法 ====================

    private Map<Integer, SasNptsEmlImg> indexImgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlImg> imgs = CollUtil.emptyIfNull(handbook == null ? null : handbook.getSasNptsEmlImgs());
        if (imgs.isEmpty()) return Map.of();
        return imgs.stream()
            .filter(i -> i != null && i.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlImg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }
}
