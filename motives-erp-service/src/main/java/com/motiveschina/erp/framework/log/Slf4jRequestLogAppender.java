package com.motiveschina.erp.framework.log;

import com.fasterxml.jackson.core.JsonGenerator;
import com.motiveschina.erp.framework.security.SecurityUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import net.logstash.logback.marker.LogstashMarker;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class Slf4jRequestLogAppender implements RequestLogAppender {
    private static final org.slf4j.Logger requestLogger = LoggerFactory.getLogger("request");

    @PostConstruct
    public void init() {
    }

    @Override
    public void append(RequestLog requestLog) {
        if (StringUtils.isBlank(requestLog.getOperation())) {
            return;
        }
        var subject = SecurityUtils.getCurrentSubject();
        requestLog.setUserId(subject.getUserId());
        var exception = RequestLogContext.getCurrentError();
        var marker = new LogstashMarker("requestLog") {
            @Override
            public void writeTo(tools.jackson.core.JsonGenerator generator) {
                generator.writePOJOProperty("request", requestLog.getRequest());
                generator.writePOJOProperty("response", requestLog.getResponse());
                generator.writeNumberProperty("duration", requestLog.getDuration());
                generator.writeStringProperty("operate", requestLog.getOperation());
                generator.writeStringProperty("client_ip", requestLog.getClientIp());
                generator.writeNumberProperty("user_id", requestLog.getUserId());
                generator.writePOJOProperty("principal", subject.getPrincipal());
            }

        };

        // 找到合适的 logger
        var logger = requestLogger;
        if (null != RequestLogContext.getHandler()) {
            logger = LoggerFactory.getLogger(RequestLogContext.getHandler());
        }

        var status = HttpStatus.valueOf(requestLog.getResponse().getStatus());

        if (status.is5xxServerError()) {
            if (logger.isErrorEnabled()) {
                if (exception.isPresent()) {
                    logger.error(marker, "response http status [{}] when [{}] executed [{}] occur exception, cost {} ms",
                        status.value(),
                        subject.getNick(),
                        requestLog.getOperation(),
                        requestLog.getDuration(),
                        exception.get());
                    return;
                }
            }
        }

        if (status.is4xxClientError()) {
            if (logger.isWarnEnabled()) {
                if (exception.isPresent()) {
                    logger.warn(marker, "response http status [{}] when [{}] executed [{}] fail, cost [{}] ms, because of : {}",
                        status.value()
                        , subject.getNick()
                        , requestLog.getOperation()
                        , requestLog.getDuration()
                        , ExceptionUtils.getRootCauseMessage(exception.get())
                        , ExceptionUtils.getRootCause(exception.get())
                    );
                    return;
                }
                logger.warn(marker, "response http status [{}] when [{}] executed [{}] fail with no reason, cost {} ms",
                    status.value(),
                    subject.getNick(),
                    requestLog.getOperation(),
                    requestLog.getDuration()
                );
                return;
            }
        }

        if (logger.isInfoEnabled()) {
            logger.info(marker, "response http status [{}] when [{}] executed [{}] successful, cost {} ms",
                status.value(),
                subject.getNick(),
                requestLog.getOperation(),
                requestLog.getDuration());
        }

    }
}
