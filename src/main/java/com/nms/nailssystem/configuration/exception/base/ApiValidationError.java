/*
 * Copyright (c) 2021.
 */

package com.nms.nailssystem.configuration.exception.base;

import lombok.Getter;
import lombok.Setter;

abstract class ApiSubError {

}

@Getter
@Setter
public class ApiValidationError extends ApiSubError {
    private String object;
    private String field;
    private Object rejectedValue;
    private String message;

    ApiValidationError(String object, String field, Object rejectedValue, String message) {
        this.object = object;
        this.field = field;
        this.rejectedValue = rejectedValue;
        this.message = message;
    }

}
