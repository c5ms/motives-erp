package com.motiveschina.erp.application.service;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.converter.StyleConverter;
import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.query.StyleQuery;
import com.motiveschina.erp.domain.core.model.StyleCategory;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.domain.sys.style.StyleStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StyleService {
    private final StyleRepository styleRepository;
    private final CustomerRepository customerRepository;
    private final SysFileRepository sysFileRepository;
    private final StyleConverter styleConverter;

    @Transactional(readOnly = true)
    public Optional<StyleDto> getById(Long id) {
        return styleRepository.findByIdWithStyleImageFile(id).map(styleConverter::toDto);
    }
    @Transactional(readOnly = true)
    public Page<StyleDto> query(StyleQuery query, Pageable pageable) {
var spec = Specifications.query(Style.class)
                .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get(Style.Fields.customer).get("id"), query.getCustomerId()))
                .and(StringUtils.isNotBlank(query.getBulkStyleNo()), (r, q, b) -> b.like(r.get(Style.Fields.bulkStyleNo), "%" + query.getBulkStyleNo() + "%"))
                .and(StringUtils.isNotBlank(query.getDevStyleNo()), (r, q, b) -> b.like(r.get(Style.Fields.devStyleNo), "%" + query.getDevStyleNo() + "%"))
                .and(StringUtils.isNotBlank(query.getStyleName()), (r, q, b) -> b.like(r.get(Style.Fields.styleName), "%" + query.getStyleName() + "%"))
                .and(StringUtils.isNotBlank(query.getProductNameCn()), (r, q, b) -> b.like(r.get(Style.Fields.productNameCn), "%" + query.getProductNameCn() + "%"))
                .and(StringUtils.isNotBlank(query.getProductNameEn()), (r, q, b) -> b.like(r.get(Style.Fields.productNameEn), "%" + query.getProductNameEn() + "%"))
                .and(StringUtils.isNotBlank(query.getStyleSeason()), (r, q, b) -> b.like(r.get(Style.Fields.styleSeason), "%" + query.getStyleSeason() + "%"))
                .and(Objects.nonNull(query.getStyleYear()), (r, q, b) -> b.equal(r.get(Style.Fields.styleYear), query.getStyleYear()))
                .and(Objects.nonNull(query.getStyleCategory()), (r, q, b) -> b.equal(r.get(Style.Fields.styleCategory), query.getStyleCategory()))
                .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(Style.Fields.status), query.getStatus()))
                .getSpec();
        return styleRepository.findAll(spec, pageable).map(styleConverter::toDto);
    }
    @Transactional(readOnly = true)
    public Page<StyleDto> search(@NonNull String keyword, Pageable pageable) {
        var kw = "%" + keyword + "%";
        var spec = Specifications.query(Style.class)
                .and((root, q, b) -> b.or(
                        b.like(root.get(Style.Fields.bulkStyleNo), kw),
                        b.like(root.get(Style.Fields.devStyleNo), kw),
                        b.like(root.get(Style.Fields.styleName), kw),
                        b.like(root.get(Style.Fields.productNameCn), kw),
                        b.like(root.get(Style.Fields.productNameEn), kw),
                        b.like(root.get(Style.Fields.styleSeason), kw)))
                .getSpec();
        return styleRepository.findAll(spec, pageable).map(styleConverter::toDto);
    }
    @Transactional(rollbackFor = Exception.class)
    public StyleDto save(StyleDto dto) {
        var style = java.util.Optional.ofNullable(dto.getId()).map(styleRepository::require).orElseGet(Style::new);
        style.setBulkStyleNo(dto.getBulkStyleNo());
        style.setDevStyleNo(dto.getDevStyleNo());
        style.setStyleName(dto.getStyleName());
        style.setProductNameCn(dto.getProductNameCn());
        style.setProductNameEn(dto.getProductNameEn());
        style.setStyleSeason(dto.getStyleSeason());
        style.setStyleYear(dto.getStyleYear());
        style.setStyleCategory(dto.getStyleCategory());
        style.setGarmentUnit(dto.getGarmentUnit());
        style.setStyleDescription(dto.getStyleDescription());
        style.setRemark(dto.getRemark());
        style.setCustomer(customerRepository.require(dto.getCustomerId()));
        style.setStyleImageFile(dto.getStyleImageFileId() != null ? sysFileRepository.require(dto.getStyleImageFileId()) : null);
        if (style.isNew()) {
            style.setStatus(StyleStatus.DRAFT);
            AssertionUtils.mustNot(styleRepository.findByCustomerIdAndBulkStyleNoAndStyleSeasonAndStyleYear(dto.getCustomerId(), dto.getBulkStyleNo(), dto.getStyleSeason(), dto.getStyleYear()).isPresent(), "该客户、大货款号、季节、年份的组合已存在，不能重复创建");
        }
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var style = styleRepository.require(id);
        AssertionUtils.must(style.getStatus() == StyleStatus.DRAFT, "只有草稿状态可删除");
        styleRepository.delete(style);
    }
    @Transactional(rollbackFor = Exception.class)
    public StyleDto submit(Long id) {
        var style = styleRepository.require(id);
        style.submit();
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }
    @Transactional(rollbackFor = Exception.class)
    public StyleDto enable(Long id) {
        var style = styleRepository.require(id);
        style.enable();
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }
    @Transactional(rollbackFor = Exception.class)
    public StyleDto disable(Long id) {
        var style = styleRepository.require(id);
        style.disable();
        styleRepository.save(style);
        return styleConverter.toDto(style);
    }
}
