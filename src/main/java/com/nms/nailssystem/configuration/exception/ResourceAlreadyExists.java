/*
 * Copyright (c) 2021.
 */

package com.nms.nailssystem.configuration.exception;

import com.nms.nailssystem.configuration.exception.base.BaseException;

public class ResourceAlreadyExists extends BaseException {

    public ResourceAlreadyExists(String message) {
        super(message);
    }

    public ResourceAlreadyExists(String title, String message, String errorCode, String debugMessage) {
        super(title, message, errorCode, debugMessage);
    }
}
