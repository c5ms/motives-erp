package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SasInvtHeadConverter;
import com.motiveschina.erp.application.model.dto.SasInvtHeadDto;
import com.motiveschina.erp.application.model.dto.SasInvtHeadImportResult;
import com.motiveschina.erp.application.model.query.SasInvtHeadQuery;
import com.motiveschina.erp.application.service.support.SasInvtHeadPdfParser;
import com.motiveschina.erp.domain.customs.sas.*;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SasInvtHeadService {

    private final SasInvtHeadRepository sasInvtHeadRepository;
    private final SasInvtHeadConverter sasInvtHeadConverter;
    private final SasInvtHeadPdfParser sasInvtHeadPdfParser;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    @Transactional(readOnly = true)
    public Page<SasInvtHeadDto> query(SasInvtHeadQuery query, Pageable pageable) {
        var spec = Specifications.query(SasInvtHead.class)
            .and(StringUtils.isNotBlank(query.getBondInvtNo()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.bondInvtNo), "%" + query.getBondInvtNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getSeqNo()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.seqNo), "%" + query.getSeqNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getBizopEtpsNm()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.bizopEtpsNm), "%" + query.getBizopEtpsNm().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getDclEtpsNm()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.dclEtpsNm), "%" + query.getDclEtpsNm().trim() + "%"))
            .getSpec();
        return sasInvtHeadRepository.findAll(spec, pageable).map(sasInvtHeadConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<SasInvtHeadDto> getById(Long id) {
        return sasInvtHeadRepository.findById(id).map(sasInvtHeadConverter::toDetailDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;
        var head = sasInvtHeadRepository.findById(id).orElse(null);
        if (head == null) return;
        applyHandbookUsageFromInvt(head, true);
        sasInvtHeadRepository.delete(head);
    }

    /**
     * 核注清单导入功能，占位兼容 PDF：
     * <p>
     * - 调用方可传入 PDF（.pdf）文件；
     * - 控制器层仅暴露一个导入入口，避免接口数量膨胀。
     */
    @Transactional(rollbackFor = Exception.class)
    public SasInvtHeadImportResult importFile(InputStream inputStream, String originalFilename) {
        String lowerName = originalFilename != null ? originalFilename.toLowerCase() : "";
        try {
            if (lowerName.endsWith(".pdf")) {
                SasInvtHead head = sasInvtHeadPdfParser.parse(inputStream);
                if (StringUtils.isBlank(head.getBondInvtNo())) {
                    return SasInvtHeadImportResult.fail("PDF 中未解析到清单编号");
                }
                if (sasInvtHeadRepository.findByBondInvtNo(head.getBondInvtNo()).isPresent()) {
                    return SasInvtHeadImportResult.fail("清单编号已存在，不允许重复导入: " + head.getBondInvtNo());
                }
                if (head.getSasInvtLists() != null) {
                    for (SasInvtList item : head.getSasInvtLists()) {
                        item.setSasInvtHead(head);
                    }
                }
                head.setSasNptsEmlHead(sasNptsEmlHeadRepository.findByEmlNo(head.getPutrecNo()));
                head = sasInvtHeadRepository.save(head);
                applyHandbookUsageFromInvt(head, false);
                int itemCount = head.getSasInvtLists() != null ? head.getSasInvtLists().size() : 0;
                return SasInvtHeadImportResult.ok(head.getId(), itemCount);
            }

            return SasInvtHeadImportResult.fail("Excel 导入暂未实现");
        } catch (Exception e) {
            return SasInvtHeadImportResult.fail("导入失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    /**
     * 核注清单导入/删除时，统一对加贸手册用量做增量处理。
     *
     * @param rollback true=删除回退（做减法）；false=导入累计（做加法）
     */
    private void applyHandbookUsageFromInvt(SasInvtHead head, boolean rollback) {
        if (head == null) return;
        List<SasInvtList> invtLists = listOrEmpty(head.getSasInvtLists());
        if (invtLists.isEmpty()) return;

        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;

        SasInvtHeadImpexpType mark = head.getImpexpMark();
        SasInvtHeadListType headListType = head.getMtpckEndprdMark();

        if (mark == SasInvtHeadImpexpType.IMPORT && headListType == SasInvtHeadListType.MATERIAL) {
            Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
            if (imgBySeqNo.isEmpty()) {
                return;
            }
            for (SasInvtList item : invtLists) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                SasNptsEmlImg img = imgBySeqNo.get(putrecSeqNo);
                if (img == null) continue;

                BigDecimal dclQty = item.getDclQty();
                BigDecimal updated = adjust(dec0(img.getImpQty()), dclQty, rollback, rollback);
                img.setImpQty(updated);
                if (img.getDclQty() != null) img.setTheorRemainImpQty(img.getDclQty().subtract(updated));
            }
        }

        if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.BULK) {
            Map<Integer, SasNptsEmlExg> exgBySeqNo = indexExgByGdsSeqNo(handbook);
            if (exgBySeqNo.isEmpty()) {
                return;
            }
            Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
            Map<Integer, List<SasNptsEmlConsume>> consumesByEndprdSeqNo = groupConsumesByEndprdSeqNo(handbook);
            boolean hasImgs = !imgBySeqNo.isEmpty();

            for (SasInvtList item : invtLists) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                BigDecimal dclQty = item.getDclQty();

                SasNptsEmlExg exg = exgBySeqNo.get(putrecSeqNo);
                if (exg != null) {
                    BigDecimal updated = adjust(dec0(exg.getExpQty()), dclQty, rollback, rollback);
                    exg.setExpQty(updated);
                    if (exg.getDclQty() != null) exg.setTheorRemainExpQty(exg.getDclQty().subtract(updated));
                }

                // 计算手册料件已消耗数量、理论剩余可消耗数量（仅更新与该成品序号相关的料件）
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
        }

        if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.MATERIAL) {
            Map<Integer, SasNptsEmlImg> imgBySeqNo = indexImgByGdsSeqNo(handbook);
            if (imgBySeqNo.isEmpty()) {
                return;
            }
            for (SasInvtList item : invtLists) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                SasNptsEmlImg img = imgBySeqNo.get(putrecSeqNo);
                if (img == null || img.getDclQty() == null) continue;

                BigDecimal dclQty = item.getDclQty();
                BigDecimal updatedConsume = adjust(dec0(img.getExpConsumeQty()), dclQty, rollback, false);
                img.setExpConsumeQty(updatedConsume);
                img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
            }
        }
        sasNptsEmlHeadRepository.save(handbook);
    }

    private static BigDecimal adjust(BigDecimal current, BigDecimal delta, boolean rollback, boolean clampToZero) {
        if (delta == null) return current;
        BigDecimal updated = rollback ? current.subtract(delta) : current.add(delta);
        return clampToZero ? updated.max(BigDecimal.ZERO) : updated;
    }

    private static BigDecimal dec0(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private static <T> List<T> listOrEmpty(List<T> list) {
        return list != null ? list : Collections.emptyList();
    }

    private static Map<Integer, SasNptsEmlImg> indexImgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlImg> imgs = handbook != null ? handbook.getSasNptsEmlImgs() : null;
        if (imgs == null || imgs.isEmpty()) return Collections.emptyMap();
        return imgs.stream()
            .filter(i -> i != null && i.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlImg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }

    private static Map<Integer, SasNptsEmlExg> indexExgByGdsSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlExg> exgs = handbook != null ? handbook.getSasNptsEmlExgs() : null;
        if (exgs == null || exgs.isEmpty()) return Collections.emptyMap();
        return exgs.stream()
            .filter(e -> e != null && e.getGdsSeqNo() != null)
            .collect(Collectors.toMap(SasNptsEmlExg::getGdsSeqNo, Function.identity(), (a, b) -> a));
    }

    private static Map<Integer, List<SasNptsEmlConsume>> groupConsumesByEndprdSeqNo(SasNptsEmlHead handbook) {
        List<SasNptsEmlConsume> consumes = handbook != null ? handbook.getSasNptsEmlConsumes() : null;
        if (consumes == null || consumes.isEmpty()) return Collections.emptyMap();
        return consumes.stream()
            .filter(c -> c != null && c.getEndprdSeqNo() != null)
            .collect(Collectors.groupingBy(SasNptsEmlConsume::getEndprdSeqNo));
    }
}

