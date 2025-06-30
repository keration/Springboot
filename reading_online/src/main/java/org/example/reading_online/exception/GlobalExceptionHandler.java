package org.example.reading_online.exception;


import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.example.reading_online.model.dto.ResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* 基础异常结构 */
    @Getter
    public static class ErrorResponse {
        private final long timestamp = System.currentTimeMillis();
        private final String path;
        private final Integer code;
        // 业务错误码
        private final String error;
        // 错误类型分类
        private final String message;
        // 详细描述

        public ErrorResponse(String path, Integer code, String error, String message) {
            this.path = path;
            this.code = code;
            this.error = error;
            this.message = message;
        }
    }

    /* 核心业务异常处理 */
    @ExceptionHandler(BusinessException.class)
    public ErrorResponse handleBusinessException(BusinessException ex,
                                                 HttpServletRequest request) {
        log.warn("Business Exception [{}] - {}", ex.getErrorCode(), ex.getMessage());
        return new ErrorResponse(
                request.getRequestURI(),
                ex.getErrorCode().getCode(),
                ex.getErrorCode().name(),
                ex.getMessage()
        );
    }

    /* 参数校验异常增强 */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ErrorResponse handleIllegalArgument(IllegalArgumentException ex,
                                               HttpServletRequest request) {
        log.warn("Validation Error: {}", ex.getMessage());
        return new ErrorResponse(
                request.getRequestURI(),
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_PARAMETER",
                ex.getMessage()
        );
    }

    /* 未预期异常处理 */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ErrorResponse handleGlobalException(Exception ex,
                                               HttpServletRequest request) {
        log.error("Unexpected Error: {}", ex.getMessage(), ex);
        return new ErrorResponse(
                request.getRequestURI(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_ERROR",
                "系统服务异常，请联系管理员"
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDTO<?>> handleValidationException(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        log.warn("参数校验失败: {}", errors);
        return ResponseEntity.badRequest().body(
                ResponseDTO.error(400, "参数校验失败", errors)
        );
    }

    /* 权限不足异常处理（需在 SecurityConfig 中配合配置）*/
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public ErrorResponse handleAccessDeniedException(AccessDeniedException ex,
                                                     HttpServletRequest request) {
        log.warn("Access Denied: Path={}, Message={}", request.getRequestURI(), ex.getMessage());
        return new ErrorResponse(
                request.getRequestURI(),
                HttpStatus.FORBIDDEN.value(),
                "ACCESS_DENIED",
                "权限不足，请联系管理员获取访问权限"
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleUploadSizeExceed(
            MaxUploadSizeExceededException e,
            HttpServletRequest request) { // 新增请求参数[3](@ref)

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        request.getRequestURI(), // 请求路径
                        400,
                        "FileTooLarge",          // 错误类型标识[7](@ref)
                        "文件大小超过限制（最大100MB）"
                ));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        request.getRequestURI(),
                        404,
                        "API_NOT_FOUND",
                        "请求的接口不存在或路径错误"
                ));
    }
}