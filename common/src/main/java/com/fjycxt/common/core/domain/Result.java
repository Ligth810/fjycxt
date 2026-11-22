package com.fjycxt.common.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T>{
    private Integer code;
    private String msg;
    private T data;//响应数据

    public static <E> Result<E> success(E data) {
        return new Result<>(0, "操作成功", data);
    }

    public static <E> Result<E> success(String message) {
        return new Result<>(0, message, null);
    }

    public static <E> Result<E> success(String message,E data) {
        return new Result<>(0, message, data);
    }

    public static <E> Result<E> error(E data) {
        return new Result<>(1, "操作失败", data);
    }

    public static <E> Result<E> error(Integer code,String message,E data) {
        return new Result<>(code, message, data);
    }

    public static Result error(String message) {
        return new Result(1, message, null);
    }

    public static <E> Result<E> error(String message,E data) {
        return new Result(1, message, data);
    }

    public static <E> Result<E> error(String message,String data) {
        return new Result(1, message, data);
    }
}