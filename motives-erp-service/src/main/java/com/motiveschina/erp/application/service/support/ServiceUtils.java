package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.motiveschina.erp.application.service.infrastructure.SerialGenerator;
import com.motiveschina.erp.domain.common.log.BizData;
import com.motiveschina.erp.domain.common.log.OperationHistory;
import com.motiveschina.erp.domain.common.log.OperationHistoryRepository;
import com.motiveschina.erp.domain.common.user.CurrentUser;
import com.motiveschina.erp.domain.common.user.CurrentUserReader;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.log.RequestLogContext;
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

    public static CurrentUser getCurrentUser() {
        return getCurrentUserReader().getCurrentUser();
    }

    public static No nextNo(NoType noType) {
        return getSerialManager().nextSerialNumberString(noType);
    }

    public void recordOperation(@Nullable CurrentUser user,
                                @NonNull DomainRoot entity,
                                @NonNull String description) {
        recordOperation(user, entity, description, Map.<String, String>of());


        DingUser dingUser = (DingUser) getCurrentUser();

    }

    public void recordOperation(@Nullable CurrentUser user,
                                @NonNull DomainRoot entity,
                                @NonNull String description,
                                @NonNull Map<String, ? extends Serializable> data) {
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
        getOperationHistoryRepository().save(domainHistory);
    }

    private OperationHistoryRepository getOperationHistoryRepository() {
        return SpringUtil.getBean(OperationHistoryRepository.class);
    }

    private SerialGenerator getSerialManager() {
        return SpringUtil.getBean(SerialGenerator.class);
    }

    private CurrentUserReader getCurrentUserReader() {
        return SpringUtil.getBean(CurrentUserReader.class);
    }

}
