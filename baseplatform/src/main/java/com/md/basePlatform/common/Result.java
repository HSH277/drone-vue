package com.md.basePlatform.common;

/**
 * 统一 API 响应格式 —— 所有 REST 接口返回此结构，前端统一解析。
 *
 * 响应 JSON 示例：
 *   {"code":200, "message":"success", "data":{...}}
 *   {"code":403, "message":"当前账号没有操作权限", "data":null}
 *
 * @param <T> data 字段的具体类型（如 Drone、List&lt;Drone&gt;、Void）
 */
public class Result<T> {

    /** 业务状态码：200=成功，401=未登录，403=无权限，500=服务器错误 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 响应数据，可为 null */
    private T data;

    /**
     * 成功响应（200）。
     * @param data 返回给前端的数据
     */
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    /**
     * 失败响应（500，默认错误码）。
     * @param message 错误描述
     */
    public static <T> Result<T> fail(String message) {
        Result<T> r = new Result<>();
        r.code = 500;
        r.message = message;
        return r;
    }

    /**
     * 失败响应（自定义错误码）。
     * @param code    业务状态码，如 401、403
     * @param message 错误描述
     */
    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    // ============== Getter / Setter ==============

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
