package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.motiveschina.erp.application.service.manager.SerialManager;
import com.motiveschina.erp.domain.common.log.BizData;
import com.motiveschina.erp.domain.common.log.OperationHistory;
import com.motiveschina.erp.domain.common.log.OperationHistoryRepository;
import com.motiveschina.erp.domain.common.user.User;
import com.motiveschina.erp.domain.common.user.UserRepository;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.DomainEvent;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.log.RequestLogContext;
import com.motiveschina.erp.framework.security.SecurityUtils;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * todo 开发期间很多上下问信息都是假的
 */
@Slf4j
@UtilityClass
public class ServiceUtils {

    public static User getCurrentUser() {
        if (SecurityUtils.isAnonymous()) {
            return User.system();
        }
        var userId = SecurityUtils.getCurrentSubject().getUserId();
        return SpringUtil.getBean(UserRepository.class).require(userId);
    }

    public static No nextNo(NoType noType) {
        return SpringUtil.getBean(SerialManager.class).nextSerialNumberString(noType);
    }

    public void recordOperation(@Nullable User user,
                                @NonNull DomainRoot entity,
                                @NonNull String description) {
        recordOperation(user, entity, description, Map.<String, String>of());
    }

    public void recordOperation(@Nullable User user,
                                @NonNull DomainRoot entity,
                                @NonNull String description,
                                @NonNull Map<String, ? extends Serializable> data) {
        var operationRecorder = SpringUtil.getBean(OperationHistoryRepository.class);
        var domainHistory = new OperationHistory();
        domainHistory.setBizData(BizData.of(entity));
        domainHistory.setAttrs(JSONUtil.parseObj(data));
        domainHistory.setOperation("UNKNOWN");
        domainHistory.setDescription(description);
        domainHistory.setOperationTime(LocalDateTime.now());
        domainHistory.setTraceId(RequestLogContext.getLog().getTraceId());
        if (null != user) {
            domainHistory.setOperatorId(user.getId());
        }
        operationRecorder.save(domainHistory);
    }

    public void publishServiceEvent(DomainEvent event) {
        SpringUtil.publishEvent(event);
    }

}
