package org.mycompany.something_service.exception;

import org.mycompany.something_service.enums.ErrorCode;


public class AppException extends RuntimeException {
    private final ErrorCode errorCode;
    public AppException( ErrorCode errorCode,String field) {
        //chỗ này truyền message lên RuntimeException
        super(errorCode.format(field));
        this.errorCode = errorCode;
    }
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
