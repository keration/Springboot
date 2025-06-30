package org.example.reading_online.exception;

import org.example.reading_online.enums.ErrorCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Object detail;

    // 基础构造器
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getDescription());
        this.errorCode = errorCode;
        this.detail = null;
    }

    // 支持动态消息
    public BusinessException(ErrorCode errorCode, String dynamicMessage) {
        super(dynamicMessage);
        this.errorCode = errorCode;
        this.detail = null;
    }

    // 包含详情数据
    public BusinessException(ErrorCode errorCode, Object detail) {
        super(errorCode.getDescription());
        this.errorCode = errorCode;
        this.detail = detail;
    }

    // 包含原始异常
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getDescription(), cause);
        this.errorCode = errorCode;
        this.detail = null;
    }
}

