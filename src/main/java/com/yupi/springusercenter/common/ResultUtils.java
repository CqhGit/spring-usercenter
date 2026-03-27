package com.yupi.springusercenter.common;

/**
 * 返回工具类
 */
public class ResultUtils {

    /**
     * 成功
     *
     * @param data
     * @param <T>
     * @return
     */
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(0, data, "ok", "");

    }

    public static <T> BaseResponse<T> failed(T data) {
        return new BaseResponse<>(1, data, "failed");

    }

    /**
     * 失败
     *
     * @param errorCode
     * @return
     */
    public static BaseResponse error(ErrorCode errorCode) {
        return new BaseResponse<>(errorCode);
    }


    public static BaseResponse error(int code, String msg, String description) {
        return new BaseResponse<>(code,  null, msg, description);
    }
    /**
     * 失败
     *
     * @param errorCode
     * @return
     */
    public static BaseResponse error(ErrorCode errorCode, String msg, String description) {
        return new BaseResponse<>(errorCode.getCode(),null,  msg, description);
    }

    /**
     * 失败
     *
     * @param errorCode
     * @return
     */
    public static BaseResponse error(ErrorCode errorCode,  String description) {
        return new BaseResponse<>(errorCode.getCode(),  description);
    }
}
