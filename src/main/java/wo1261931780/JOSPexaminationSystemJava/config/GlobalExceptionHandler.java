package wo1261931780.JOSPexaminationSystemJava.config;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理所有Controller层抛出的异常,返回标准格式的错误信息
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String DEFAULT_VALIDATION_MSG = "请求参数校验失败";

    /**
     * @RequestBody 上的 @Valid 校验失败
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ShowResult<?> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining("; "));
        log.warn("请求体参数校验失败: {}", msg);
        return ShowResult.sendError(msg.isBlank() ? DEFAULT_VALIDATION_MSG : msg);
    }

    /**
     * 表单/对象绑定校验失败
     */
    @ExceptionHandler(BindException.class)
    public ShowResult<?> handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining("; "));
        log.warn("参数绑定校验失败: {}", msg);
        return ShowResult.sendError(msg.isBlank() ? DEFAULT_VALIDATION_MSG : msg);
    }

    /**
     * @Validated 方法参数（@RequestParam / @PathVariable）校验失败
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ShowResult<?> handleConstraintViolation(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(violation -> violation.getMessage())
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining("; "));
        log.warn("方法参数校验失败: {}", msg);
        return ShowResult.sendError(msg.isBlank() ? DEFAULT_VALIDATION_MSG : msg);
    }

    /**
     * Spring MVC 内置方法参数校验失败
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ShowResult<?> handleHandlerMethodValidation(HandlerMethodValidationException e) {
        String msg = e.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.joining("; "));
        log.warn("请求参数校验失败: {}", msg);
        return ShowResult.sendError(msg.isBlank() ? DEFAULT_VALIDATION_MSG : msg);
    }

    /**
     * 缺少必填请求参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ShowResult<?> handleMissingServletRequestParameter(MissingServletRequestParameterException e) {
        return ShowResult.sendError("缺少必填参数: " + e.getParameterName());
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ShowResult<?> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e) {
        return ShowResult.sendError("参数格式不正确: " + e.getName());
    }

    /**
     * 请求体无法解析
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ShowResult<?> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        return ShowResult.sendError("请求体格式不正确");
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ShowResult<?> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        return ShowResult.sendError("系统异常,请稍后重试: " + e.getMessage());
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    public ShowResult<?> handleNullPointerException(NullPointerException e) {
        log.error("空指针异常: {}", e.getMessage(), e);
        return ShowResult.sendError("系统异常,请联系管理员");
    }

    /**
     * 处理参数非法异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ShowResult<?> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("参数非法异常: {}", e.getMessage(), e);
        return ShowResult.sendError("参数错误: " + e.getMessage());
    }

    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ShowResult<?> handleException(Exception e) {
        log.error("未知异常: {}", e.getMessage(), e);
        return ShowResult.sendError("系统异常,请稍后重试");
    }
}
