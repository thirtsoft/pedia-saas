package com.wokite.net.shared.web.response;

public class ResponseVOBuilder<T> {

    private String status;
    private String result;
    private ResponseErrorVO error;
    private T data;

    public ResponseVOBuilder<T> addData(T data) {
        this.data = data;
        this.status = "SUCCESS";
        this.result = "OK";
        return this;
    }

    public ResponseVOBuilder<T> addError(String code, String message) {
        this.status = "ERROR";
        this.result = "ERROR";
        this.error = new ResponseErrorVO(code, message);
        return this;
    }

    public ResponseVO<T> build() {
        if (error != null) {
            return new ResponseVO<>(
                    status,
                    result,
                    new ResponseErrorVO(error.getCode(), error.getMessage(), error.getDescription())
            );
        }

        return new ResponseVO<>(status, result, data);
    }
}