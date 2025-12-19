package com.motiveschina.erp.framework.web;

import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.NotFoundException;
import com.motiveschina.erp.framework.core.Problem;
import com.motiveschina.erp.framework.core.ValidationProblem;
import com.motiveschina.erp.framework.log.RequestLogContext;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.core.MethodParameter;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.HttpMediaTypeException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


@Slf4j
@ControllerAdvice
public class MotivesExceptionHandler {

    @ResponseBody
    @ApiResponse(description = "Bad Request", responseCode = "400")
    @ApiResponse(description = "No Authority", responseCode = "403")
    @ApiResponse(description = "Not Found", responseCode = "404")
    @ApiResponse(description = "Internal Server Error", responseCode = "500")
    @ExceptionHandler({
        Exception.class,
    })
    public ResponseEntity<Problem> on(Exception e) {
        HttpStatus status;

        //400 - payload
        if (e instanceof HttpMessageConversionException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Problem.badRequest(ExceptionUtils.getRootCauseMessage(e)));
        } else if (e instanceof TypeMismatchException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Problem.badRequest(ExceptionUtils.getRootCauseMessage(e)));
        } else if (e instanceof ServletRequestBindingException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Problem.badRequest(ExceptionUtils.getRootCauseMessage(e)));
        } else if (e instanceof HandlerMethodValidationException ex) {
            var problem = ValidationProblem.empty();
            for (ParameterErrors beanResult : ex.getBeanResults()) {
                for (ObjectError allError : beanResult.getAllErrors()) {
                    problem.addField(new ValidationProblem.Field(allError.getObjectName(), allError.getCode(), allError.getDefaultMessage()));
                }
            }
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
        }
        else if (e instanceof BindException ex) {
            var problem = ValidationProblem.empty();
            ex.getAllErrors()
                .stream()
                .filter(objectError -> objectError instanceof FieldError)
                .map(objectError -> (FieldError) objectError)
                .map(fieldError -> new ValidationProblem.Field(fieldError.getField(), fieldError.getCode(), fieldError.getDefaultMessage()))
                .forEach(problem::addField);
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
        }

        // 403
        else if (e instanceof AccessDeniedException) {
            var problem = Problem.forbidden( e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
        }

        //404
        else if (e instanceof NoHandlerFoundException) {
            status = HttpStatus.NOT_FOUND;
        } else if (e instanceof NoResourceFoundException) {
            status = HttpStatus.NOT_FOUND;
        }

        // 415 405
        else if (e instanceof HttpMediaTypeException) {
            status = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        } else if (e instanceof HttpRequestMethodNotSupportedException) {
            status = HttpStatus.METHOD_NOT_ALLOWED;
        }

        // dynamic
        else if (e instanceof ResponseStatusException ex) {
            status = HttpStatus.valueOf(ex.getStatusCode().value());
        }

        // inner error system
        else if (e instanceof BusinessException ex) {
            var problem = Problem.of(ex.getError(), ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
        } else if (e instanceof NotFoundException ex) {
            var problem = Problem.notFound(ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
        }

        // 500
        else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            var problem = Problem.serverError(ExceptionUtils.getRootCauseMessage(e));
            if (log.isDebugEnabled()) {
                return ResponseEntity.status(status).body(problem);
            }
            if (RequestLogContext.getCurrentError().isEmpty()) {
                log.error(e.getMessage(), ExceptionUtils.getRootCause(e));
            }
        }

        return ResponseEntity.status(status).build();
    }

}
