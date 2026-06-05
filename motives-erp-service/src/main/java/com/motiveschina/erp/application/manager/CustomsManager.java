package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shipment.imp.MaterialBonded;
import com.motiveschina.erp.domain.shipment.singwindow.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 关务管理器
 * 职责：核注清单导入/删除时的手册用量同步
 */
@Component
@RequiredArgsConstructor
public class CustomsManager {

    // ==================== 公开方法（场景分发） ====================

    /**
     * 统一入口：根据核注清单类型分发到对应场景方法
     * <p>
     * 场景：Service 层不关心具体类型，统一调用此方法
     * <br>
     * 分发规则：根据 impexpMark + mtpckEndprdMark 组合判断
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

        if (mark == SasInvtHeadImpexpType.IMPORT && headListType == SasInvtHeadListType.MATERIAL) {
            syncMaterialImportUsage(head, rollback);
        } else if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.BULK) {
            syncBulkExportUsage(head, rollback);
        } else if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.MATERIAL) {
            syncMaterialShipmentUsage(head, rollback);
        }
    }

    // ==================== 公开方法（三种场景） ====================

    /**
     * 同步料件进口用量
     * <p>
     * 场景：核注清单为料件进口（IMPORT + MATERIAL）
     * <br>
     * 流程：遍历清单明细 → 计算进口数量 → 更新手册料件用量
     * </p>
     */
    public void syncMaterialImportUsage(SasInvtHead head, boolean rollback) {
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
            if (img == null) continue;

            BigDecimal dclQty = item.getDclQty();
            // 公式：impQty = 现有 + 申报数量（回退时做减法，clamp到0）
            BigDecimal updated = adjust(NumberUtil.nullToZero(img.getImpQty()), dclQty, rollback, rollback);
            img.setImpQty(updated);
            // 公式：theorRemainImpQty = dclQty - impQty
            if (img.getDclQty() != null) {
                img.setTheorRemainImpQty(NumberUtil.sub(img.getDclQty(), updated));
            }
        }
    }

    /**
     * 同步成品出口用量
     * <p>
     * 场景：核注清单为成品出口（EXPORT + BULK）
     * <br>
     * 流程：遍历清单明细 → 计算成品出口数量 → 计算料件消耗数量 → 更新手册用量
     * </p>
     */
    public void syncBulkExportUsage(SasInvtHead head, boolean rollback) {
        if (head == null) return;
        List<SasInvtList> invtLists = CollUtil.emptyIfNull(head.getSasInvtLists());
        if (invtLists.isEmpty()) return;

        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;

        Map<Integer, SasNptsEmlExg> exgBySeqNo = indexExgByGdsSeqNo(handbook);
        if (exgBySeqNo.isEmpty()) return;

        Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
        Map<Integer, List<SasNptsEmlConsume>> consumesByEndprdSeqNo = groupConsumesByEndprdSeqNo(handbook);
        boolean hasImgs = !imgBySeqNo.isEmpty();

        for (SasInvtList item : invtLists) {
            if (item == null || item.getDclQty() == null) continue;
            Integer putrecSeqNo = item.getPutrecSeqNo();
            if (putrecSeqNo == null) continue;
            BigDecimal dclQty = item.getDclQty();

            SasNptsEmlExg exg = exgBySeqNo.get(putrecSeqNo);
            if (exg != null) {
                // 公式：expQty = 现有 + 申报数量（回退时做减法，clamp到0）
                BigDecimal updated = adjust(NumberUtil.nullToZero(exg.getExpQty()), dclQty, rollback, rollback);
                exg.setExpQty(updated);
                // 公式：theorRemainExpQty = dclQty - expQty
                if (exg.getDclQty() != null) {
                    exg.setTheorRemainExpQty(NumberUtil.sub(exg.getDclQty(), updated));
                }
            }

            if (!hasImgs) continue;
            List<SasNptsEmlConsume> consumes = consumesByEndprdSeqNo.getOrDefault(putrecSeqNo, Collections.emptyList());
            if (consumes.isEmpty()) continue;
            for (SasNptsEmlConsume consume : consumes) {
                if (consume == null || consume.getMtpckSeqNo() == null || consume.getMtpckUcnsQty() == null) continue;
                SasNptsEmlImg img = imgBySeqNo.get(consume.getMtpckSeqNo());
                if (img == null || img.getDclQty() == null) continue;

                // 公式：消耗数量 = 单耗 × 出口数量（四舍五入到2位小数）
                BigDecimal consumeQty = NumberUtil.mul(consume.getMtpckUcnsQty(), dclQty);
                consumeQty = NumberUtil.round(consumeQty, 2);
                // 规则：expConsumeQty 历史上允许出现负数（用于对账回退/补录），保持原逻辑不做 clamp
                BigDecimal updatedConsume = adjust(NumberUtil.nullToZero(img.getExpConsumeQty()), consumeQty, rollback, false);
                img.setExpConsumeQty(updatedConsume);
                // 公式：theorRemainExpConsumeQty = dclQty - expConsumeQty
                img.setTheorRemainExpConsumeQty(NumberUtil.sub(img.getDclQty(), img.getExpConsumeQty()));
            }
        }
    }

    /**
     * 同步料件出运用量
     * <p>
     * 场景：核注清单为料件出口（EXPORT + MATERIAL）
     * <br>
     * 流程：遍历清单明细 → 计算消耗数量 → 更新手册料件用量
     * </p>
     */
    public void syncMaterialShipmentUsage(SasInvtHead head, boolean rollback) {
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
            // 公式：expConsumeQty = 现有消耗 + 申报数量（回退时做减法）
            BigDecimal updatedConsume = adjust(NumberUtil.nullToZero(img.getExpConsumeQty()), dclQty, rollback, false);
            img.setExpConsumeQty(updatedConsume);
            // 公式：theorRemainExpConsumeQty = dclQty - expConsumeQty
            img.setTheorRemainExpConsumeQty(NumberUtil.sub(img.getDclQty(), img.getExpConsumeQty()));
        }
    }

    // ==================== 私有方法（内部实现） ====================

    /**
     * 增量/回退调整
     * <p>
     * 场景：核注清单导入/删除时，调整手册用量
     * <br>
     * 流程：根据 rollback 标志决定加法或减法
     * </p>
     */
    private BigDecimal adjust(BigDecimal current, BigDecimal delta, boolean rollback, boolean clampToZero) {
        if (delta == null) return current;
        // 公式：rollback=false → 加法；rollback=true → 减法
        BigDecimal updated = rollback
            ? NumberUtil.sub(current, delta)
            : NumberUtil.add(current, delta);
        // 规则：clampToZero=true → 结果不低于0（用于进口/出口数量）
        return clampToZero ? NumberUtil.max(updated, BigDecimal.ZERO) : updated;
    }

    /**
     * 构建料件索引（按序号）
     */
    private Map<Integer, SasNptsEmlImg> indexImgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlImg> imgs = CollUtil.emptyIfNull(handbook == null ? null : handbook.getSasNptsEmlImgs());
        if (imgs.isEmpty()) return Map.of();
        return imgs.stream()
            .filter(i -> i != null && i.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlImg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }

    /**
     * 构建成品索引（按序号）
     */
    private Map<Integer, SasNptsEmlExg> indexExgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlExg> exgs = CollUtil.emptyIfNull(handbook == null ? null : handbook.getSasNptsEmlExgs());
        if (exgs.isEmpty()) return Map.of();
        return exgs.stream()
            .filter(e -> e != null && e.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlExg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }

    /**
     * 构建单耗分组（按成品序号）
     */
    private Map<Integer, List<SasNptsEmlConsume>> groupConsumesByEndprdSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlConsume> consumes = CollUtil.emptyIfNull(handbook == null ? null : handbook.getSasNptsEmlConsumes());
        if (consumes.isEmpty()) return Map.of();
        return consumes.stream()
            .filter(c -> c != null && c.getEndprdSeqNo() != null)
            .collect(Collectors.groupingBy(SasNptsEmlConsume::getEndprdSeqNo));
    }

    /**
     * 基于保税物料核算料件进口用量
     * <p>
     * 场景：ImportOrderService 新增/编辑/删除保税物料时调用
     * <br>
     * 流程：根据手册项号匹配料件 → 更新进口数量 → 计算剩余数量
     * <br>
     * 匹配规则：emlImgNo 对应 SasNptsEmlImg.gdsSeqNo
     * </p>
     */
    public void applyUsageFromMaterialBonded(MaterialBonded bonded, boolean rollback) {
        if (bonded == null) return;
        
        SasNptsEmlHead handbook = bonded.getEmlHead();
        if (handbook == null) return;
        
        Integer emlImgNo = bonded.getEmlImgNo();
        if (emlImgNo == null) return;
        
        BigDecimal bondedQty = bonded.getBondedQty();
        if (bondedQty == null) return;
        
        // 匹配手册料件：emlImgNo 对应 gdsSeqNo
        Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
        SasNptsEmlImg img = imgBySeqNo.get(emlImgNo);
        if (img == null) return;
        
        // 公式：impQty = 现有 + 保税数量（回退时做减法，clamp到0）
        BigDecimal updated = adjust(NumberUtil.nullToZero(img.getImpQty()), bondedQty, rollback, true);
        img.setImpQty(updated);
        
        // 公式：theorRemainImpQty = dclQty - impQty
        if (img.getDclQty() != null) {
            img.setTheorRemainImpQty(NumberUtil.sub(img.getDclQty(), updated));
        }
    }
}
