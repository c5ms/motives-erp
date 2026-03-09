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
import java.util.Objects;
import java.util.Optional;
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
        var handbook = head.getSasNptsEmlHead();
        if (handbook != null && head.getSasInvtLists() != null && !head.getSasInvtLists().isEmpty()) {
            rollbackHandbookUsageFromInvt(head);
            sasNptsEmlHeadRepository.save(handbook);
        }
        sasInvtHeadRepository.delete(head);
    }

    /**
     * 删除核注清单时回退关联加贸手册的已进/出口数量与理论剩余数量（与导入时的累计逻辑对称）。
     * <p>
     * - 当进出口标识为进口且料件成品标识为料件：按清单表体备案序号==手册料件商品序号匹配，手册料件 已进口数量-=清单申报数量，理论剩余进口数量=手册申报数量-已进口数量；
     * - 当进出口标识为出口且料件成品标识为成品：按清单表体备案序号==手册成品商品序号匹配，手册成品 已出口数量-=清单申报数量，理论剩余出口数量=手册申报数量-已出口数量。
     */
    private void rollbackHandbookUsageFromInvt(SasInvtHead head) {
        if (head == null || head.getSasInvtLists() == null || head.getSasInvtLists().isEmpty()) return;
        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;
        SasInvtHeadImpexpType mark = head.getImpexpMark();
        SasInvtHeadListType listType = head.getMtpckEndprdMark();
        if (mark == null) return;
        if (mark == SasInvtHeadImpexpType.IMPORT && listType == SasInvtHeadListType.MATERIAL) {
            if (handbook.getSasNptsEmlImgs() == null || handbook.getSasNptsEmlImgs().isEmpty()) return;
            for (SasInvtList item : head.getSasInvtLists()) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (putrecSeqNo == null) continue;
                SasNptsEmlImg img = handbook.getSasNptsEmlImgs().stream()
                    .filter(i -> putrecSeqNo.equals(i.getGdsSeqNo()))
                    .findFirst()
                    .orElse(null);
                if (img == null) continue;
                BigDecimal current = img.getImpQty() != null ? img.getImpQty() : BigDecimal.ZERO;
                BigDecimal rolled = current.subtract(item.getDclQty()).max(BigDecimal.ZERO);
                img.setImpQty(rolled);
                if (img.getDclQty() != null) {
                    img.setTheorRemainImpQty(img.getDclQty().subtract(rolled));
                }
            }
        } else if (mark == SasInvtHeadImpexpType.EXPORT && listType == SasInvtHeadListType.BULK) {
            if (handbook.getSasNptsEmlExgs() == null || handbook.getSasNptsEmlExgs().isEmpty()) return;
            for (SasInvtList item : head.getSasInvtLists()) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (putrecSeqNo == null) continue;
                // 计算手册成品已出口数量、理论剩余可出口数量
                SasNptsEmlExg exg = handbook.getSasNptsEmlExgs().stream()
                    .filter(e -> putrecSeqNo.equals(e.getGdsSeqNo()))
                    .findFirst()
                    .orElse(null);
                if (exg == null) continue;
                BigDecimal current = exg.getExpQty() != null ? exg.getExpQty() : BigDecimal.ZERO;
                BigDecimal rolled = current.subtract(item.getDclQty()).max(BigDecimal.ZERO);
                exg.setExpQty(rolled);
                if (exg.getDclQty() != null) {
                    exg.setTheorRemainExpQty(exg.getDclQty().subtract(rolled));
                }
                // 计算手册料件已消耗数量、理论剩余可消耗数量
                var mtpckSeqNoMap = handbook.getSasNptsEmlConsumes().stream()
                    .filter(c -> putrecSeqNo.equals(c.getEndprdSeqNo()))
                    .collect(Collectors.toMap(SasNptsEmlConsume::getMtpckSeqNo, SasNptsEmlConsume::getMtpckUcnsQty));
                handbook.getSasNptsEmlImgs().forEach(img -> {
                    if (mtpckSeqNoMap.containsKey(img.getGdsSeqNo())) {
                        BigDecimal consume = mtpckSeqNoMap.get(img.getGdsSeqNo()).multiply(item.getDclQty()).divide(BigDecimal.ONE, 2, RoundingMode.HALF_UP);
                        BigDecimal existExpConsumeQty = img.getExpConsumeQty() != null ? img.getExpConsumeQty() : BigDecimal.ZERO;
                        img.setExpConsumeQty(existExpConsumeQty.subtract(consume));
                        img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
                    }
                });
            }
        } else if (mark == SasInvtHeadImpexpType.EXPORT && listType == SasInvtHeadListType.MATERIAL) {
            if (handbook.getSasNptsEmlImgs() == null || handbook.getSasNptsEmlImgs().isEmpty()) return;
            for (SasInvtList item : head.getSasInvtLists()) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                SasNptsEmlImg img = handbook.getSasNptsEmlImgs().stream()
                    .filter(i -> putrecSeqNo.equals(i.getGdsSeqNo()))
                    .findFirst()
                    .orElse(null);
                if (img == null) continue;
                BigDecimal current = img.getExpConsumeQty() != null ? img.getExpConsumeQty() : BigDecimal.ZERO;
                BigDecimal updated = current.subtract(item.getDclQty());
                img.setExpConsumeQty(updated);
                img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
            }

        }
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
                updateHandbookUsageFromInvt(head);
                int itemCount = head.getSasInvtLists() != null ? head.getSasInvtLists().size() : 0;
                return SasInvtHeadImportResult.ok(head.getId(), itemCount);
            }

            return SasInvtHeadImportResult.fail("Excel 导入暂未实现");
        } catch (Exception e) {
            return SasInvtHeadImportResult.fail("导入失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    /**
     * 根据核注清单导入结果回写加贸手册料件/成品的已进出口数量与理论剩余数量。
     * <p>
     * - 当进出口标识为 IMPORT：按商品序号匹配手册料件表体（SasNptsEmlImg），img.impQty += dclQty，theorRemainImpQty = img.dclQty - img.impQty；
     * - 当进出口标识为 EXPORT：按商品序号匹配手册成品表体（SasNptsEmlExg），exg.expQty += dclQty，theorRemainExpQty = exg.dclQty - exg.expQty。
     */
    private void updateHandbookUsageFromInvt(SasInvtHead head) {
        if (head == null || head.getSasInvtLists() == null || head.getSasInvtLists().isEmpty()) return;
        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;
        SasInvtHeadImpexpType mark = head.getImpexpMark();
        SasInvtHeadListType headListType = head.getMtpckEndprdMark();
        if (mark == null) return;
        if (mark == SasInvtHeadImpexpType.IMPORT && headListType == SasInvtHeadListType.MATERIAL) {
            if (handbook.getSasNptsEmlImgs() == null || handbook.getSasNptsEmlImgs().isEmpty()) return;
            for (SasInvtList item : head.getSasInvtLists()) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                SasNptsEmlImg img = handbook.getSasNptsEmlImgs().stream()
                    .filter(i -> putrecSeqNo.equals(i.getGdsSeqNo()))
                    .findFirst()
                    .orElse(null);
                if (img == null) continue;
                BigDecimal current = img.getImpQty() != null ? img.getImpQty() : BigDecimal.ZERO;
                BigDecimal updated = current.add(item.getDclQty());
                img.setImpQty(updated);
                if (img.getDclQty() != null) {
                    img.setTheorRemainImpQty(img.getDclQty().subtract(updated));
                }
            }
        } else if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.BULK) {
            if (handbook.getSasNptsEmlExgs() == null || handbook.getSasNptsEmlExgs().isEmpty()) return;
            for (SasInvtList item : head.getSasInvtLists()) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                SasNptsEmlExg exg = handbook.getSasNptsEmlExgs().stream()
                    .filter(e -> putrecSeqNo.equals(e.getGdsSeqNo()))
                    .findFirst()
                    .orElse(null);
                if (exg == null) continue;
                BigDecimal current = exg.getExpQty() != null ? exg.getExpQty() : BigDecimal.ZERO;
                BigDecimal updated = current.add(item.getDclQty());
                exg.setExpQty(updated);
                if (exg.getDclQty() != null) {
                    exg.setTheorRemainExpQty(exg.getDclQty().subtract(updated));
                }
                // 计算手册料件已消耗数量、理论剩余可消耗数量
                var mtpckSeqNoMap = handbook.getSasNptsEmlConsumes().stream()
                    .filter(c -> putrecSeqNo.equals(c.getEndprdSeqNo()))
                    .collect(Collectors.toMap(SasNptsEmlConsume::getMtpckSeqNo, SasNptsEmlConsume::getMtpckUcnsQty));
                handbook.getSasNptsEmlImgs().forEach(img -> {
                    if (mtpckSeqNoMap.containsKey(img.getGdsSeqNo())) {
                        BigDecimal consume = mtpckSeqNoMap.get(img.getGdsSeqNo()).multiply(item.getDclQty()).divide(BigDecimal.ONE, 2, RoundingMode.HALF_UP);
                        BigDecimal existExpConsumeQty = img.getExpConsumeQty() != null ? img.getExpConsumeQty() : BigDecimal.ZERO;
                        img.setExpConsumeQty(existExpConsumeQty.add(consume));
                        img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
                    }
                });
            }
        } else if (mark == SasInvtHeadImpexpType.EXPORT && headListType == SasInvtHeadListType.MATERIAL) {
            if (handbook.getSasNptsEmlImgs() == null || handbook.getSasNptsEmlImgs().isEmpty()) return;
            for (SasInvtList item : head.getSasInvtLists()) {
                if (item == null || item.getDclQty() == null) continue;
                Integer putrecSeqNo = item.getPutrecSeqNo();
                if (Objects.isNull(putrecSeqNo)) continue;
                SasNptsEmlImg img = handbook.getSasNptsEmlImgs().stream()
                    .filter(i -> putrecSeqNo.equals(i.getGdsSeqNo()))
                    .findFirst()
                    .orElse(null);
                if (img == null) continue;
                BigDecimal current = img.getExpConsumeQty() != null ? img.getExpConsumeQty() : BigDecimal.ZERO;
                BigDecimal updated = current.add(item.getDclQty());
                img.setExpConsumeQty(updated);
                img.setTheorRemainExpConsumeQty(img.getDclQty().subtract(img.getExpConsumeQty()));
            }
        }
        sasNptsEmlHeadRepository.save(handbook);
    }
}

