package com.cuentas.demo.exception;

import com.cuentas.demo.util.MessageConstants;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, String id) {
        super(resource + MessageConstants.MSG_RESOURCE_NOT_FOUND_ID + id);
    }
}
