package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.query.MaterialDevRequestQuery;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequest;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestFilter;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestRepository;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaterialDevRequestService {

    private final MaterialDevRequestRepository materialDevRequestRepository;
    private final MaterialDevApplyRepository materialDevApplyRepository;
    private final MaterialRepository materialRepository;

    @Transactional(readOnly = true)
    public Page<MaterialDevRequest> query(MaterialDevRequestQuery query, Pageable pageable) {
        var filter = MaterialDevRequestFilter.builder()
            .applyNo(query.getApplyNo())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .build();
        return materialDevRequestRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevRequest startDevelop(Long id) {
        var request = materialDevRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == MaterialDevRequestStatus.PENDING, "仅待开发状态可开始开发");
        request.startDevelop();
        materialDevRequestRepository.save(request);

        var apply = request.getApply();
        if (apply != null) {
            apply.toDeveloping();
            materialDevApplyRepository.save(apply);
        }

        return request;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDevRequest complete(Long id, Long completedMaterialId) {
        var request = materialDevRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == MaterialDevRequestStatus.DEVELOPING, "仅开发中状态可完成");
        var material = materialRepository.require(completedMaterialId);
        request.complete(material);
        materialDevRequestRepository.save(request);

        var apply = request.getApply();
        if (apply != null) {
            apply.toCompleted();
            materialDevApplyRepository.save(apply);
        }

        return request;
    }

    /** 取消开发：仅开发中(DEVELOPING)可取消，需求回退为待开发，申请回退为已提交。 */
    @Transactional(rollbackFor = Exception.class)
    public MaterialDevRequest cancelDevelop(Long id) {
        var request = materialDevRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == MaterialDevRequestStatus.DEVELOPING, "仅开发中状态可取消开发");
        request.cancelDevelop();
        materialDevRequestRepository.save(request);

        var apply = request.getApply();
        if (apply != null) {
            apply.toSubmitted();
            materialDevApplyRepository.save(apply);
        }

        return request;
    }

    /** 撤回完成：仅已完成(COMPLETED)可撤回，需求回退为开发中，申请同步为开发中。 */
    @Transactional(rollbackFor = Exception.class)
    public MaterialDevRequest revoke(Long id) {
        var request = materialDevRequestRepository.require(id);
        AssertionUtils.must(request.getStatus() == MaterialDevRequestStatus.COMPLETED, "仅已完成状态可撤回完成");
        request.revoke();
        materialDevRequestRepository.save(request);

        var apply = request.getApply();
        if (apply != null) {
            apply.toDeveloping();
            materialDevApplyRepository.save(apply);
        }

        return request;
    }
}
