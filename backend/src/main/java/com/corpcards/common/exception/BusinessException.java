//Thrown when the record exists but the operation is not allowed due to business rules
package com.corpcards.common.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
