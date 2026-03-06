package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InvtHeadTypeConverter;
import com.motiveschina.erp.application.model.dto.InvtHeadTypeDto;
import com.motiveschina.erp.application.model.dto.InvtHeadTypeImportResult;
import com.motiveschina.erp.application.model.query.InvtHeadTypeQuery;
import com.motiveschina.erp.application.service.support.InvtHeadTypePdfParser;
import com.motiveschina.erp.domain.customs.sas.InvtHeadType;
import com.motiveschina.erp.domain.customs.sas.InvtHeadTypeRepository;
import com.motiveschina.erp.domain.customs.sas.InvtListType;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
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
        if (id == null || !invtHeadTypeRepository.existsById(id)) {
            return;
        }
        invtHeadTypeRepository.deleteById(id);
    }

    /**
     * 核注清单导入功能，占位兼容 Excel / PDF：
     * <p>
     * - 调用方可传入 Excel（.xls/.xlsx）或 PDF（.pdf）文件；
     * - 当前优先实现 PDF 解析，Excel 导入仍保留 TODO 以便后续扩展；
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
                int itemCount = head.getInvtListTypes() != null ? head.getInvtListTypes().size() : 0;
                return InvtHeadTypeImportResult.ok(head.getId(), itemCount);
            }

            // TODO Excel 导入实现：参考 SasNptsEmlService#importExcel，解析 Excel 表头/表体后组装 InvtHeadType + InvtListType 并落库
            return InvtHeadTypeImportResult.fail("Excel 导入暂未实现");
        } catch (Exception e) {
            return InvtHeadTypeImportResult.fail("导入失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }
}

