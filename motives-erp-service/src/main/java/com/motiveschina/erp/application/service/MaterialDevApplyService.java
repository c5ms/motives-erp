package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialDevApplyDto;
import com.motiveschina.erp.application.model.query.MaterialDevApplyQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevApply;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyFilter;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyStatus;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequest;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestStatus;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialDevApplyService {

    private final CustomerRepository customerRepository;
    private final MaterialDevApplyRepository materialDevApplyRepository;
    private final MaterialDevRequestRepository materialDevRequestRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevApply save(MaterialDevApplyDto dto) {
        var apply = Optional.ofNullable(dto.getId()).map(materialDevApplyRepository::require).orElseGet(MaterialDevApply::new);
        AssertionUtils.must(apply.getStatus() == null || apply.getStatus() == MaterialDevApplyStatus.DRAFT, "非草稿不可编辑");

        apply.setCategory(dto.getCategory());
        apply.setCustomer(customerRepository.require(dto.getCustomerId()));
        apply.setDescription(dto.getDescription());
        apply.setStyleNo(dto.getStyleNo());
        apply.setRequiredDeliveryDate(dto.getRequiredDeliveryDate());
        apply.setRemark(dto.getRemark());

        if (apply.isNew()) {
            apply.setNo(ServiceUtils.nextNo(NoType.MATERIAL_DEVELOPMENT_REQUEST));
            apply.setStatus(MaterialDevApplyStatus.DRAFT);
        }

        return materialDevApplyRepository.save(apply);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var apply = materialDevApplyRepository.require(id);
        AssertionUtils.must(apply.getStatus() == MaterialDevApplyStatus.DRAFT, "非草稿不可删除");
        materialDevRequestRepository.findByApplyId(id).ifPresent(materialDevRequestRepository::delete);
        materialDevApplyRepository.delete(apply);
    }

    @Transactional(readOnly = true)
    public Page<MaterialDevApply> query(MaterialDevApplyQuery query, Pageable pageable) {
        var filter = MaterialDevApplyFilter.builder()
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .build();
        return materialDevApplyRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevApply submit(Long id) {
        var apply = materialDevApplyRepository.require(id);
        AssertionUtils.must(apply.getStatus() == MaterialDevApplyStatus.DRAFT, "非草稿不可提交");
        apply.submit();
        materialDevApplyRepository.save(apply);

        var request = new MaterialDevRequest();
        request.setApply(apply);
        request.setCategory(apply.getCategory());
        request.setCustomer(apply.getCustomer());
        request.setStyleNo(apply.getStyleNo());
        request.setRemark(apply.getRemark());
        request.setStatus(MaterialDevRequestStatus.PENDING);
        materialDevRequestRepository.save(request);

        return apply;
    }

    /** 撤销提交：仅已提交(SUBMITTED)可撤销，申请回退为草稿并删除关联开发需求。 */
    @Transactional(rollbackFor = Exception.class)
    public MaterialDevApply revoke(Long id) {
        var apply = materialDevApplyRepository.require(id);
        AssertionUtils.must(apply.getStatus() == MaterialDevApplyStatus.SUBMITTED, "仅已提交状态可撤销");
        materialDevRequestRepository.findByApplyId(id).ifPresent(materialDevRequestRepository::delete);
        apply.revokeSubmit();
        return materialDevApplyRepository.save(apply);
    }
}
