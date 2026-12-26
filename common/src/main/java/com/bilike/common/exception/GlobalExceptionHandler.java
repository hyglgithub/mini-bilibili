package com.bilike.common.exception;

import com.bilike.common.utils.Result;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Objects;

/**
 * 全局异常处理器，将业务与校验异常转换为统一响应体。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理方法级权限拒绝，返回 403 与统一响应体。
     *
     * @param e 权限拒绝异常
     * @return 无权限响应
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result forbidden(AccessDeniedException e) {
        return Result.forbidden("无权限访问");
    }

    // 处理异常
    /**
     * 返回服务异常响应。
     *
     * @param e e 参数
     * @return 服务异常响应
     */
    @ExceptionHandler(Exception.class)
    public Result ex(Exception e){
        // 业务异常：返回明确错误文案，避免统一变成"服务异常"
        if (e instanceof BiLikeException) {
            return Result.failed(e.getMessage());
        }
        // 处理注解验证异常
        if (e instanceof MethodArgumentNotValidException) {
            // BeanValidation GET object param
            BindException ex = (MethodArgumentNotValidException) e;
            return Result.validateFailed(Objects.requireNonNull(ex.getBindingResult().getFieldError()).getDefaultMessage());
        }
        else if (e instanceof ConstraintViolationException) {
            // BeanValidation GET simple param
            ConstraintViolationException ex = (ConstraintViolationException) e;
            return Result.validateFailed(Objects.requireNonNull(ex.getConstraintViolations().iterator().next().getMessage()));
        }
        else if (e instanceof BindException) {
            // BeanValidation GET object param
            BindException ex = (BindException) e;
            return Result.validateFailed(Objects.requireNonNull(ex.getBindingResult().getFieldError()).getDefaultMessage());
        }
        else if (e instanceof HttpMessageNotReadableException) {
            HttpMessageNotReadableException ex = (HttpMessageNotReadableException) e;
            return Result.validateFailed("参数错误");
        }

        StringBuilder message = new StringBuilder(Objects.toString(e.getMessage(), e.getClass().getSimpleName()));
        for (StackTraceElement stackTraceElement : e.getStackTrace()) {
            message.append("\n").append(stackTraceElement);
        }
        log.error(String.valueOf(message));
        return Result.failed("服务异常，请稍后重试");
    }
}
