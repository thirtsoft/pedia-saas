package com.wokite.net.shared.web.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseErrorVO {

    private String code;
    private String message;
    private String description;

    public ResponseErrorVO(
            String code,
            String message
    ) {
        this.code = code;
        this.message = message;
        this.description = message;
    }
}