package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InvtHeadTypeConverter;
import com.motiveschina.erp.application.model.dto.InvtHeadTypeDto;
import com.motiveschina.erp.application.model.dto.InvtHeadTypeImportResult;
import com.motiveschina.erp.application.model.query.InvtHeadTypeQuery;
import com.motiveschina.erp.application.service.support.InvtHeadTypePdfParser;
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
public class InvtHeadTypeService {

    private final InvtHeadTypeRepository invtHeadTypeRepository;
    private final InvtHeadTypeConverter invtHeadTypeConverter;
    private final InvtHeadTypePdfParser invtHeadTypePdfParser;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    @Transactional(readOnly = true)
    public Page<InvtHeadTypeDto> query(InvtHeadTypeQuery query, Pageable pageable) {
        var spec = Specifications.query(InvtHeadType.class)
            .and(StringUtils.isNotBlank(query.getBondInvtNo()), (root, q, cb) ->
                cb.like(root.get(InvtHeadType.Fields.bondInvtNo), "%" + query.getBondInvtNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getSeqNo()), (root, q, cb) ->
                cb.like(root.get(InvtHeadType.Fields.seqNo), "%" + query.getSeqNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getBizopEtpsNm()), (root, q, cb) ->
                cb.like(root.get(InvtHeadType.Fields.bizopEtpsNm), "%" + query.getBizopEtpsNm().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getDclEtpsNm()), (root, q, cb) ->
                cb.like(root.get(InvtHeadType.Fields.dclEtpsNm), "%" + query.getDclEtpsNm().trim() + "%"))
            .getSpec();
        return invtHeadTypeRepository.findAll(spec, pageable).map(invtHeadTypeConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<InvtHeadTypeDto> getById(Long id) {
        return invtHeadTypeRepository.findById(id).map(invtHeadTypeConverter::toDetailDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;
        var head = invtHeadTypeRepository.findById(id).orElse(null);
        if (head == null) return;
        var handbook = head.getSasNptsEmlHead();
        if (handbook != null && head.getInvtListTypes() != null && !head.getInvtListTypes().isEmpty()) {
            rollbackHandbookUsageFromInvt(head);
            sasNptsEmlHeadRepository.save(handbook);
        }
        invtHeadTypeRepository.delete(head);
    }

    /**
     * 删除核注清单时回退关联加贸手册的已进/出口数量与理论剩余数量（与导入时的累计逻辑对称）。
     * <p>
     * - 当进出口标识为进口且料件成品标识为料件：按清单表体备案序号==手册料件商品序号匹配，手册料件 已进口数量-=清单申报数量，理论剩余进口数量=手册申报数量-已进口数量；
     * - 当进出口标识为出口且料件成品标识为成品：按清单表体备案序号==手册成品商品序号匹配，手册成品 已出口数量-=清单申报数量，理论剩余出口数量=手册申报数量-已出口数量。
     */
    private void rollbackHandbookUsageFromInvt(InvtHeadType head) {
        if (head == null || head.getInvtListTypes() == null || head.getInvtListTypes().isEmpty()) return;
        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;
        InvtHeadImpexpType mark = head.getImpexpMark();
        InvtHeadListType listType = head.getMtpckEndprdMark();
        if (mark == null) return;
        if (mark == InvtHeadImpexpType.IMPORT && listType == InvtHeadListType.MATERIAL) {
            if (handbook.getSasNptsEmlImgs() == null || handbook.getSasNptsEmlImgs().isEmpty()) return;
            for (InvtListType item : head.getInvtListTypes()) {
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
        } else if (mark == InvtHeadImpexpType.EXPORT && listType == InvtHeadListType.BULK) {
            if (handbook.getSasNptsEmlExgs() == null || handbook.getSasNptsEmlExgs().isEmpty()) return;
            for (InvtListType item : head.getInvtListTypes()) {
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
        }
    }

    /**
     * 核注清单导入功能，占位兼容 PDF：
     * <p>
     * - 调用方可传入 PDF（.pdf）文件；
     * - 控制器层仅暴露一个导入入口，避免接口数量膨胀。
     */
    @Transactional(rollbackFor = Exception.class)
    public InvtHeadTypeImportResult importFile(InputStream inputStream, String originalFilename) {
        String lowerName = originalFilename != null ? originalFilename.toLowerCase() : "";
        try {
            if (lowerName.endsWith(".pdf")) {
                InvtHeadType head = invtHeadTypePdfParser.parse(inputStream);
                if (StringUtils.isBlank(head.getBondInvtNo())) {
                    return InvtHeadTypeImportResult.fail("PDF 中未解析到清单编号");
                }
                if (invtHeadTypeRepository.findByBondInvtNo(head.getBondInvtNo()).isPresent()) {
                    return InvtHeadTypeImportResult.fail("清单编号已存在，不允许重复导入: " + head.getBondInvtNo());
                }
                if (head.getInvtListTypes() != null) {
                    for (InvtListType item : head.getInvtListTypes()) {
                        item.setInvtHeadType(head);
                    }
                }
                head.setSasNptsEmlHead(sasNptsEmlHeadRepository.findByEmlNo(head.getPutrecNo()));
                head = invtHeadTypeRepository.save(head);
                updateHandbookUsageFromInvt(head);
                int itemCount = head.getInvtListTypes() != null ? head.getInvtListTypes().size() : 0;
                return InvtHeadTypeImportResult.ok(head.getId(), itemCount);
            }

            return InvtHeadTypeImportResult.fail("Excel 导入暂未实现");
        } catch (Exception e) {
            return InvtHeadTypeImportResult.fail("导入失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    /**
     * 根据核注清单导入结果回写加贸手册料件/成品的已进出口数量与理论剩余数量。
     * <p>
     * - 当进出口标识为 IMPORT：按商品序号匹配手册料件表体（SasNptsEmlImg），img.impQty += dclQty，theorRemainImpQty = img.dclQty - img.impQty；
     * - 当进出口标识为 EXPORT：按商品序号匹配手册成品表体（SasNptsEmlExg），exg.expQty += dclQty，theorRemainExpQty = exg.dclQty - exg.expQty。
     */
    private void updateHandbookUsageFromInvt(InvtHeadType head) {
        if (head == null || head.getInvtListTypes() == null || head.getInvtListTypes().isEmpty()) return;
        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) return;
        InvtHeadImpexpType mark = head.getImpexpMark();
        InvtHeadListType headListType = head.getMtpckEndprdMark();
        if (mark == null) return;
        if (mark == InvtHeadImpexpType.IMPORT && headListType == InvtHeadListType.MATERIAL) {
            if (handbook.getSasNptsEmlImgs() == null || handbook.getSasNptsEmlImgs().isEmpty()) return;
            for (InvtListType item : head.getInvtListTypes()) {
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
        } else if (mark == InvtHeadImpexpType.EXPORT && headListType == InvtHeadListType.BULK) {
            if (handbook.getSasNptsEmlExgs() == null || handbook.getSasNptsEmlExgs().isEmpty()) return;
            for (InvtListType item : head.getInvtListTypes()) {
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
        }
        sasNptsEmlHeadRepository.save(handbook);
    }
}

