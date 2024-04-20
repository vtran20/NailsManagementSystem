/*
 * Copyright (c) 2021.
 */

package com.nms.nailssystem.configuration.exception;

import com.nms.nailssystem.configuration.exception.base.BaseException;

public class ResourceNotFoundException extends BaseException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String title, String message, String errorCode, String debugMessage) {
        super(title, message, errorCode, debugMessage);
    }
}