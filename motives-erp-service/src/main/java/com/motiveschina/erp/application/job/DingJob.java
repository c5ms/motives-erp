package com.motiveschina.erp.application.job;

import com.motiveschina.erp.application.service.DingApprovalService;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalRepository;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DingJob {

    private final DingApprovalRepository dingApprovalRepository;
    private final DingApprovalService dingApprovalService;


   // @Scheduled(fixedRate = 1000*60*5)
    @Transactional(rollbackFor = Exception.class)
    public void refreshApproval() {
        log.info("开始刷新钉钉审批");
        try {
            List<DingApproval> runningApprovals = dingApprovalRepository.findByStatus(DingApprovalStatus.RUNNING);
            for (DingApproval approval : runningApprovals) {
                if (StringUtils.isNotBlank(approval.getProcessInstanceId())) {
                    try {
                        dingApprovalService.refreshFromProcessInstance(approval);
                        log.info("成功刷新审批，processInstanceId={}", approval.getProcessInstanceId());
                    } catch (Exception e) {
                        log.error("刷新审批失败，processInstanceId={}", approval.getProcessInstanceId(), e);
                    }
                }
            }
            log.info("完成刷新钉钉审批");
        } catch (Exception e) {
            log.error("刷新钉钉审批失败", e);
        }
    }

}
