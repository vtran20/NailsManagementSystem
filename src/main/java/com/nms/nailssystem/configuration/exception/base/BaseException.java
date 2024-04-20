/*
 * Copyright (c) 2021.
 */

package com.nms.nailssystem.configuration.exception.base;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaseException extends RuntimeException {
    
    private String title;
    private String errorCode;
    private String debugMessage;

    public BaseException(String message) {
        super(message);
    }

    public BaseException(String title, String message, String errorCode, String debugMessage) {
        super(message);
        this.title = title;
        this.errorCode = errorCode;
        this.debugMessage = debugMessage;
    }

}
