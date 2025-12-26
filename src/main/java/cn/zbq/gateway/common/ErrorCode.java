package cn.zbq.gateway.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 错误码
 *
 * @author zbq
 * @since 2025/12/21
 */
@Data
@AllArgsConstructor
public class ErrorCode {

    private int code;

    private String message;

    public static final ErrorCode SUCCESS = new ErrorCode(0, "操作成功");

    public static final ErrorCode ERROR = new ErrorCode(502, "网关开小差了");

    public static final ErrorCode INVALID_ARGUMENT = new ErrorCode(400, "参数错误");

    public static final ErrorCode UNAUTHORIZED = new ErrorCode(401, "未授权");

    public static final ErrorCode FORBIDDEN = new ErrorCode(403, "没有权限访问");

    public static final ErrorCode RESOURCE_NOT_FOUND = new ErrorCode(404, "请求的资源不存在");

    public static final ErrorCode DUPLICATE_RESOURCE = new ErrorCode(409, "资源已存在");

    public static final ErrorCode USER_NOT_FOUND = new ErrorCode(50001, "用户不存在");

    public static final ErrorCode USER_NOT_ACTIVATED = new ErrorCode(50002, "用户未激活");

    public static final ErrorCode TOKEN_EXPIRED = new ErrorCode(50003, "token已过期");

    public static final ErrorCode SMS_ERROR = new ErrorCode(50004, "短信异常");

    public static final ErrorCode SIGN_NOT_MATCH = new ErrorCode(50005, "签名不匹配");

    public static final ErrorCode REQ_SYS_ERROR = new ErrorCode(50006, "内部系统请求异常，请稍后重试");

    public static final ErrorCode MISS_PARAMS_ERROR = new ErrorCode(50007, "缺少必要参数");

    public static final ErrorCode SERVER_ERROR = new ErrorCode(50008, "服务暂不可用，请稍后重试");

    public static final ErrorCode PROCESS_FAIL = new ErrorCode(50009, "处理失败");
}
