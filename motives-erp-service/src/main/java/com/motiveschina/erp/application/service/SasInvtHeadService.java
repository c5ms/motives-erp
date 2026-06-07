package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SasInvtHeadConverter;
import com.motiveschina.erp.application.model.dto.SasInvtHeadDto;
import com.motiveschina.erp.application.model.dto.SasInvtHeadImportResult;
import com.motiveschina.erp.application.model.query.SasInvtHeadQuery;
import com.motiveschina.erp.application.manager.CustomsManager;
import com.motiveschina.erp.application.service.support.SasInvtHeadExcelParser;
import com.motiveschina.erp.application.service.support.SasInvtHeadPdfParser;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHead;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtHeadRepository;
import com.motiveschina.erp.domain.shipment.singlewindow.SasInvtList;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.shipment.singlewindow.SasNptsEmlHeadRepository;
import com.motiveschina.erp.framework.core.Specifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SasInvtHeadService {

    private final SasInvtHeadRepository sasInvtHeadRepository;
    private final SasInvtHeadConverter sasInvtHeadConverter;
    private final SasInvtHeadPdfParser sasInvtHeadPdfParser;
    private final SasInvtHeadExcelParser sasInvtHeadExcelParser;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final CustomsManager customsManager;

    @Transactional(readOnly = true)
    public Page<SasInvtHeadDto> query(SasInvtHeadQuery query, Pageable pageable) {
        var spec = Specifications.query(SasInvtHead.class)
            .and(StringUtils.isNotBlank(query.getBondInvtNo()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.bondInvtNo), "%" + query.getBondInvtNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getSeqNo()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.seqNo), "%" + query.getSeqNo().trim() + "%"))
            .and(StringUtils.isNotBlank(query.getPutrecNo()), (root, q, cb) ->
                cb.like(root.get(SasInvtHead.Fields.putrecNo), "%" + query.getPutrecNo().trim() + "%"))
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
     * 核注清单导入功能，支持 PDF 和 Excel：
     * <p>
     * - 调用方可传入 PDF（.pdf）或 Excel（.xls, .xlsx）文件；
     * - 控制器层仅暴露一个导入入口，避免接口数量膨胀。
     */
    @Transactional(rollbackFor = Exception.class)
    public SasInvtHeadImportResult importFile(InputStream inputStream, String originalFilename) {
        String lowerName = originalFilename != null ? originalFilename.toLowerCase() : "";
        try {
            SasInvtHead head;
            if (lowerName.endsWith(".pdf")) {
                head = sasInvtHeadPdfParser.parse(inputStream);
            } else if (lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx")) {
                head = sasInvtHeadExcelParser.parse(inputStream);
            } else {
                return SasInvtHeadImportResult.fail("仅支持 PDF 或 Excel 文件");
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
        SasNptsEmlHead handbook = head.getSasNptsEmlHead();
        if (handbook == null) {
            return;
        }
        // 统一委托给 SasHandbookUsageManager，保持原有增量/回退逻辑
        customsManager.applyUsageFromInvt(head, rollback);
        // 在 Service 层统一持久化手册
        sasNptsEmlHeadRepository.save(handbook);
    }
}
