package com.wokite.net.shared.web.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseVO<T> {

    private String status;
    private String result;
    private ResponseErrorVO error;
    private T data;

    public ResponseVO() {
    }

    public ResponseVO(
            String status,
            String result,
            T data
    ) {
        this.status = status;
        this.result = result;
        this.data = data;
    }

    public ResponseVO(
            String status,
            String result,
            ResponseErrorVO error
    ) {
        this.status = status;
        this.result = result;
        this.error = new ResponseErrorVO(error.getCode(), error.getMessage(), error.getDescription());
    }
}