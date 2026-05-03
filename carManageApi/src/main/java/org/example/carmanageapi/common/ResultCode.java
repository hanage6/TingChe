package org.example.carmanageapi.common;

/**
 * 响应状态码常量
 */
public class ResultCode {

    /**
     * 成功
     */
    public static final Integer SUCCESS = 200;

    /**
     * 失败
     */
    public static final Integer ERROR = 500;

    /**
     * 未授权 (401)
     */
    public static final Integer UNAUTHORIZED = 401;

    /**
     * 禁止访问 (403)
     */
    public static final Integer FORBIDDEN = 403;

    /**
     * 未找到 (404)
     */
    public static final Integer NOT_FOUND = 404;

    /**
     * 请求参数错误
     */
    public static final Integer BAD_REQUEST = 400;

    /**
     * 服务器内部错误
     */
    public static final Integer INTERNAL_SERVER_ERROR = 500;

    /**
     * Token 过期或无效
     */
    public static final Integer TOKEN_EXPIRED = 401;

    /**
     * Token 无效
     */
    public static final Integer TOKEN_INVALID = 401;

    /**
     * 业务异常
     */
    public static final Integer BUSINESS_ERROR = 500;

    /**
     * 数据不存在
     */
    public static final Integer DATA_NOT_FOUND = 404;

    /**
     * 数据已存在
     */
    public static final Integer DATA_ALREADY_EXISTS = 409;

    /**
     * 操作被拒绝
     */
    public static final Integer OPERATION_DENIED = 403;
}
