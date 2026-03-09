package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.customs.sas.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 加贸手册与核注清单之间用量（已进/出口、已消耗、理论剩余）的统一计算 Manager。
 * <p>
 * 提供「增量」和「回退」两种模式，供应用层在不同 Service 中复用，避免 service 相互依赖。
 */
@Component
@RequiredArgsConstructor
public class SasManager {

    /**
     * 根据核注清单对加贸手册用量做增量/回退计算。
     *
     * @param head     核注清单表头（含表体）
     * @param rollback true=删除回退（做减法，且对已进/出口数量做 max(0)）；false=导入累计（做加法）
     */
    public void applyUsageFromInvt(SasInvtHead head, boolean rollback) {
        if (head == null) return;
        List<SasInvtList> invtLists = listOrEmpty(head.getSasInvtLists());
        if (invtLists.isEmpty()) return;

        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;

        SasInvtHeadImpexpType mark = head.getImpexpMark();
        SasInvtHeadListType headListType = head.getMtpckEndprdMark();
        if (mark == null || headListType == null) return;

        if (mark == SasInvtHeadImpexpType.IMPORT && headListType == SasInvtHeadListType.MATERIAL) {
            Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
            if (imgBySeqNo.isEmpty()) return;
            for (SasInvtList item : invtLists) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (putrecSeqNo == null) continue;
                SasNptsEmlImg img = imgBySeqNo.get(putrecSeqNo);
                if (img == null) continue;

                BigDecimal dclQty = item.getDclQty();
                BigDecimal updated = adjust(dec0(img.getImpQty()), dclQty, rollback, rollback);
                img.setImpQty(updated);
                if (img.getDclQty() != null) img.setTheorRemainImpQty(img.getDclQty().subtract(updated));
            }
            return;
        }

        if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.BULK) {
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
                    BigDecimal updated = adjust(dec0(exg.getExpQty()), dclQty, rollback, rollback);
                    exg.setExpQty(updated);
                    if (exg.getDclQty() != null) exg.setTheorRemainExpQty(exg.getDclQty().subtract(updated));
                }

                if (!hasImgs) continue;
                List<SasNptsEmlConsume> consumes = consumesByEndprdSeqNo.getOrDefault(putrecSeqNo, Collections.emptyList());
                if (consumes.isEmpty()) continue;
                for (SasNptsEmlConsume consume : consumes) {
                    if (consume == null || consume.getMtpckSeqNo() == null || consume.getMtpckUcnsQty() == null) continue;
                    SasNptsEmlImg img = imgBySeqNo.get(consume.getMtpckSeqNo());
                    if (img == null || img.getDclQty() == null) continue;

                    BigDecimal consumeQty = consume.getMtpckUcnsQty().multiply(dclQty).setScale(2, RoundingMode.HALF_UP);
                    // expConsumeQty 历史上允许出现负数（用于对账回退/补录），保持原逻辑不做 clamp
                    BigDecimal updatedConsume = adjust(dec0(img.getExpConsumeQty()), consumeQty, rollback, false);
                    img.setExpConsumeQty(updatedConsume);
                    img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
                }
            }
            return;
        }

        if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.MATERIAL) {
            Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
            if (imgBySeqNo.isEmpty()) return;
            for (SasInvtList item : invtLists) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (putrecSeqNo == null) continue;
                SasNptsEmlImg img = imgBySeqNo.get(putrecSeqNo);
                if (img == null || img.getDclQty() == null) continue;

                BigDecimal dclQty = item.getDclQty();
                BigDecimal updatedConsume = adjust(dec0(img.getExpConsumeQty()), dclQty, rollback, false);
                img.setExpConsumeQty(updatedConsume);
                img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
            }
        }
    }

    private BigDecimal adjust(BigDecimal current, BigDecimal delta, boolean rollback, boolean clampToZero) {
        if (delta == null) return current;
        BigDecimal updated = rollback ? current.subtract(delta) : current.add(delta);
        return clampToZero ? updated.max(BigDecimal.ZERO) : updated;
    }

    private BigDecimal dec0(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private <T> List<T> listOrEmpty(List<T> list) {
        return list != null ? list : Collections.emptyList();
    }

    private Map<Integer, SasNptsEmlImg> indexImgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlImg> imgs = handbook != null ? handbook.getSasNptsEmlImgs() : null;
        if (imgs == null || imgs.isEmpty()) return Collections.emptyMap();
        return imgs.stream()
            .filter(i -> i != null && i.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlImg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }

    private Map<Integer, SasNptsEmlExg> indexExgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlExg> exgs = handbook != null ? handbook.getSasNptsEmlExgs() : null;
        if (exgs == null || exgs.isEmpty()) return Collections.emptyMap();
        return exgs.stream()
            .filter(e -> e != null && e.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlExg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }

    private Map<Integer, List<SasNptsEmlConsume>> groupConsumesByEndprdSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlConsume> consumes = handbook != null ? handbook.getSasNptsEmlConsumes() : null;
        if (consumes == null || consumes.isEmpty()) return Collections.emptyMap();
        return consumes.stream()
            .filter(c -> c != null && c.getEndprdSeqNo() != null)
            .collect(Collectors.groupingBy(SasNptsEmlConsume::getEndprdSeqNo));
    }
}

