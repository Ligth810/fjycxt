package com.fjycxt.pojo;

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

    //快速返回操作成功响应结果(带响应数据)
    public static <E> Result<E> success(E data) {
        return new Result<>(0, "操作成功", data);
    }

    public static <E> Result<E> success(String message,E data) {
        return new Result<>(0, message, data);
    }

    //快速返回操作成功响应结果
    public static <E> Result<E> successMsg(String message) {
        return new Result<>(0, message, null);
    }

    public static <E> Result<E> error(String message) {
        return new Result<>(1, message, null);
    }
}