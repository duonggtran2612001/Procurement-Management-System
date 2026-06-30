package org.mycompany.something_service.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {

    DATA_DUPLICATED(1001,"%s already existed", HttpStatus.BAD_REQUEST),
    NOT_FOUND(1002,"%s not found ", HttpStatus.NOT_FOUND),
    UNAUTHORIZED(401,"%s", HttpStatus.UNAUTHORIZED),
    UNVERIFIED(401,"User is unverified",HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(401,"Refresh token expired", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(401,"Invalid token", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(403,"Access denied", HttpStatus.FORBIDDEN),
    VALIDATION_FAILED(400,"Validation failed", HttpStatus.BAD_REQUEST),
    PERMISSION_IN_USE(2000,"Permission is assigned to roles",HttpStatus.BAD_REQUEST),
    ROLE_IN_USE(2001,"Role is assigned to users",HttpStatus.BAD_REQUEST),
    ;

    ErrorCode(int code,String message,HttpStatusCode httpStatusCode) {
        this.code=code;
        this.message = message;
        this.httpStatusCode=httpStatusCode;
    }

    private final int code;
    private final String message;
    private final HttpStatusCode  httpStatusCode;

    public String format(Object ... args) {
        return String.format(message, args);
    }

}
