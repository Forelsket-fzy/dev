package org.fangzy.result;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Result<T> {

    private int code;
    private String message;
    private T data;

    public static Result success() {
        return new Result(200, "操作成功", null);
    }

    public static Result error(String message) {
        return new Result(500, message, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result(200, "操作成功", data);
    }

    @Override
    public String toString() {
        return "{" +
                "code=" + code +
                ", msg='" + message + '\'' +
                ", data=" + data + "}";
    }
}
