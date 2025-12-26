package cn.zbq.gateway.config;


import cn.zbq.gateway.common.ApiException;
import cn.zbq.gateway.common.ErrorCode;
import cn.zbq.gateway.common.R;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import reactor.netty.http.client.PrematureCloseException;

import java.net.ConnectException;
import java.net.NoRouteToHostException;

/**
 * 全局异常处理
 * 处理所有未捕获的异常，返回统一的错误响应
 *
 * @author zbq
 * @since 2025/12/21
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 请求参数类型异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R<String> methodArgumentTypeMismatchExceptionHandler(MethodArgumentTypeMismatchException e) {
        log.error("请求参数类型异常:{}", e.getMessage(), e);
        return R.error(ErrorCode.INVALID_ARGUMENT.getCode(), String.format("请求参数类型错误: %s", e.getMessage()));
    }

    /**
     * 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<?> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException e) {
        log.error("参数校验异常:{}", e.getMessage(), e);
        FieldError fieldError = e.getBindingResult().getFieldError();
        assert fieldError != null;
        return R.error(ErrorCode.INVALID_ARGUMENT.getCode(), String.format("请求参数异常: %s", fieldError.getDefaultMessage()));
    }

    /**
     * MVC参数绑定异常
     */
    @ExceptionHandler(BindException.class)
    public R<?> bindExceptionHandler(BindException e) {
        log.error("MVC参数绑定异常:{}", e.getMessage(), e);
        FieldError fieldError = e.getFieldError();
        assert fieldError != null;
        return R.error(ErrorCode.INVALID_ARGUMENT.getCode(), String.format("请求参数异常: %s", fieldError.getDefaultMessage()));
    }

    /**
     * Validator 校验不通过异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public R<?> constraintViolationExceptionHandler(ConstraintViolationException e) {
        log.error("Validator 校验不通过异常:{}", e.getMessage(), e);
        ConstraintViolation<?> constraintViolation = e.getConstraintViolations().iterator().next();
        return R.error(ErrorCode.INVALID_ARGUMENT.getCode(), String.format("请求参数异常: %s", constraintViolation.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public R<?> MaxUploadSizeExceededExceptionHandler(MaxUploadSizeExceededException e) {
        log.error("上传异常:{}", e.getMessage(), e);
        return R.error(ErrorCode.ERROR.getCode(), "文件太大");
    }

    @ExceptionHandler(PrematureCloseException.class)
    public R<?> runtimeExceptionHandler(PrematureCloseException e) {
        log.error("连接关闭:{}", e.getMessage(), e);
        return R.error(ErrorCode.REQ_SYS_ERROR);
    }

    @ExceptionHandler(ConnectException.class)
    public R<?> runtimeExceptionHandler(ConnectException e) {
        log.error("连接异常:{}", e.getMessage(), e);
        return R.error(ErrorCode.REQ_SYS_ERROR);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public R<?> runtimeExceptionHandler(NoResourceFoundException e) {
        log.error("资源不存在:{}", e.getMessage());
        return R.error(ErrorCode.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(NoRouteToHostException.class)
    public R<?> runtimeExceptionHandler(NoRouteToHostException e) {
        log.error("路由异常:{}", e.getMessage());
        return R.error(ErrorCode.SERVER_ERROR);
    }

    /**
     * api异常
     */
    @ExceptionHandler(ApiException.class)
    public R<?> apiExceptionHandler(ApiException e) {
        log.error("Api异常:{}", e.getMessage());
        return R.error(e.getCode(), e.getMessage());
    }

    /**
     * 默认异常
     */
    @ExceptionHandler(Exception.class)
    public R<?> exceptionHandler(Exception e) {
        log.error("默认异常:{}", e.getMessage(), e);
        return R.error(ErrorCode.ERROR);
    }
}
