package org.example.reading_online.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 系统错误码枚举
 * 编码规则：模块编码(2位) + 具体错误码(3位) = 5位数字
 *
 * 模块划分：
 * 10-基础服务 11-用户模块 12-认证授权
 * 20-内容管理 21-小说模块 22-章节模块 23-评论模块
 * 30-分类标签 31-分类模块 32-标签模块
 * 90-系统通用
 */
@Getter
public enum ErrorCode {
    /* ------------------------ 基础服务模块 (10xxxx) ------------------------ */
    /** 参数校验失败 */
    PARAMETER_VALIDATION_ERROR(10001, "参数校验失败", HttpStatus.BAD_REQUEST),
    INVALID_PARAMETER(10002, "请求参数非法", HttpStatus.BAD_REQUEST),
    /* ------------------------ 用户模块 (11xxxx) -------------------------- */
    /** 用户认证失败 */
    USER_AUTH_FAILED(11001, "用户认证失败", HttpStatus.UNAUTHORIZED),
    /** 无操作权限 */
    PERMISSION_DENIED(11002, "无操作权限", HttpStatus.FORBIDDEN),
    /** 用户名已存在 */
    USERNAME_CONFLICT(11003, "用户名已存在", HttpStatus.CONFLICT),
    /** 邮箱已被注册 */
    EMAIL_CONFLICT(11004, "邮箱已被注册", HttpStatus.CONFLICT),
    /** 用户不存在 */
    USER_NOT_FOUND(11005, "用户不存在", HttpStatus.NOT_FOUND),
    INVALID_ROLE(11006, "无效的角色类型", HttpStatus.BAD_REQUEST),
    BOOKSHELF_DUPLICATE(11007, "书籍已在书架中存在", HttpStatus.CONFLICT),

    /* ---------------------- 内容管理模块 (20xxxx) ------------------------ */
    /** 小说不存在 */
    NOVEL_NOT_FOUND(21001, "小说不存在", HttpStatus.NOT_FOUND),
    DUPLICATE_NOVEL_TITLE(21003, "小说标题已存在", HttpStatus.CONFLICT), // 新增错误码


    /** 章节不存在 */
    CHAPTER_NOT_FOUND(22001, "章节不存在", HttpStatus.NOT_FOUND),
    /** 章节标题重复 */
    CHAPTER_TITLE_CONFLICT(22002, "章节标题已存在", HttpStatus.CONFLICT),

    /** 评论创建失败 */
    COMMENT_CREATE_FAILED(23001, "评论创建失败", HttpStatus.INTERNAL_SERVER_ERROR),
    /** 包含敏感词 */
    CONTENT_SENSITIVE_WORD(23002, "内容包含敏感词", HttpStatus.BAD_REQUEST),
    /** 评分超出范围 */
    RATING_OUT_OF_RANGE(23003, "评分需在0.5-5.0之间", HttpStatus.BAD_REQUEST),
    /** 评论不存在 */
    COMMENT_NOT_FOUND(23004, "评论不存在", HttpStatus.NOT_FOUND), // 新增错误码
    /** 重复点赞操作 */
    LIKE_DUPLICATE(23005, "请勿重复点赞", HttpStatus.CONFLICT),      // 新增错误码
    /* 阅读进度模块 */
    PROGRESS_UPDATE_FAILED(23006, "阅读进度更新失败", HttpStatus.INTERNAL_SERVER_ERROR),

    /* ---------------------- 分类标签模块 (30xxxx) ------------------------ */
    /** 分类不存在 */
    CATEGORY_NOT_FOUND(31001, "分类不存在", HttpStatus.NOT_FOUND),
    /** 分类名称冲突 */
    CATEGORY_NAME_CONFLICT(31002, "分类名称已存在", HttpStatus.CONFLICT),
    /** 分类标签数量超限 */
    CATEGORY_TAG_LIMIT(31003, "分类最多允许添加{max}个标签", HttpStatus.BAD_REQUEST),
    CATEGORY_CONFLICT(31004, "分类操作冲突", HttpStatus.CONFLICT),             // 新增
    CATEGORY_HAS_TAGS(31005, "分类下存在关联标签无法删除", HttpStatus.BAD_REQUEST),

    /** 标签不存在 */
    TAG_NOT_FOUND(32001, "标签不存在", HttpStatus.NOT_FOUND),
    /** 标签名称冲突 */
    TAG_NAME_CONFLICT(32002, "标签名称已存在", HttpStatus.CONFLICT),
    /** 标签未关联 */
    TAG_NOT_LINKED(32003, "标签未关联当前分类", HttpStatus.BAD_REQUEST),
    TAG_CONFLICT(32004, "标签操作冲突", HttpStatus.CONFLICT),                 // 新增
    TAG_ALREADY_LINKED(32005, "标签已关联当前分类", HttpStatus.CONFLICT),       // 新增
    TAG_HAS_CATEGORIES(32006, "标签已关联分类无法删除", HttpStatus.BAD_REQUEST),

    /* ------------------------ 系统通用模块 (90xxxx) ----------------------- */
    /** 系统内部错误 */
    INTERNAL_SERVER_ERROR(90001, "系统内部错误", HttpStatus.INTERNAL_SERVER_ERROR),
    /** 数据库操作失败 */
    DATABASE_OPERATION_FAILED(90002, "数据库操作失败", HttpStatus.INTERNAL_SERVER_ERROR),
    /** 第三方服务异常 */
    THIRD_PARTY_SERVICE_ERROR(90003, "外部服务调用失败", HttpStatus.BAD_GATEWAY);

    /**
     * 完整错误码（5位数字）
     */
    private final int code;

    /**
     * 错误描述（支持占位符）
     */
    private final String description;

    /**
     * 关联的HTTP状态码
     */
    private final HttpStatus httpStatus;

    ErrorCode(int code, String description, HttpStatus httpStatus) {
        this.code = code;
        this.description = description;
        this.httpStatus = httpStatus;
    }

    /**
     * 生成带动态参数的错误描述
     * @param params 动态参数
     * @return 格式化后的错误信息
     */
    public String formatDescription(Object... params) {
        return String.format(this.description, params);
    }
}