package com.fjycxt.system.exception;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.domain.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理 @Valid @RequestBody 参数校验失败抛出的异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public <T> Result<T> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 获取第一个错误信息
        String errorMessage = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("参数校验失败");
        return Result.error(errorMessage);
    }

    /**
     * 处理 @Validated 在Controller方法参数上校验失败抛出的异常
     * 通常是 @RequestParam、@PathVariable 等参数校验
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public <T> Result<T> handleConstraintViolationException(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(","));
        return Result.error(msg);
    }

    /**
     * 处理 @Valid 在非 @RequestBody 参数上校验失败抛出的异常
     */
    @ExceptionHandler(BindException.class)
    public <T> Result<T> handleBindException(BindException e) {
        String errorMessage = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("参数绑定失败");
        return Result.error(errorMessage);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public <T> Result<T> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        return Result.error("文件大小不能超过3MB");
    }

    /**
     * 业务异常，保留业务错误码与附加数据（如服务端时间戳）
     */
    @ExceptionHandler(ServiceException.class)
    public Result<Object> handleServiceException(ServiceException e) {
        Integer code = e.getCode() == null ? 1 : e.getCode();
        return new Result<>(code, e.getMessage(), e.getData());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        return Result.error(e.getMessage());
    }
}