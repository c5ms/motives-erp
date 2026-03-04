package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InvtHeadTypeConverter;
import com.motiveschina.erp.application.model.dto.InvtHeadTypeDto;
import com.motiveschina.erp.application.model.query.InvtHeadTypeQuery;
import com.motiveschina.erp.domain.customs.sas.InvtHeadType;
import com.motiveschina.erp.domain.customs.sas.InvtHeadTypeRepository;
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

    /**
     * 预留 Excel 导入核注清单功能。
     * TODO: 参考 SasNptsEmlService#importExcel，实现核注清单表头/表体从 Excel 解析与落库。
     */
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(InputStream inputStream) {
        // TODO 实现核注清单 Excel 导入逻辑
    }
}

