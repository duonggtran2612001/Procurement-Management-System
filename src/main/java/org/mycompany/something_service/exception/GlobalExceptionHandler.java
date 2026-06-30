package org.mycompany.something_service.exception;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.dto.response.ApiResponse;
//import org.mycompany.something_service.dto.response.ErrorRes;

import org.mycompany.something_service.enums.ErrorCode;
import org.springframework.http.HttpStatus;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.util.List;
import java.util.Map;


@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class
GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<Map<String,String>>>> handleValidateException(MethodArgumentNotValidException ex) {
        List<Map<String,String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> Map.of("message",err.getDefaultMessage(),"field",err.getField())).toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ErrorCode.VALIDATION_FAILED.getCode(), ErrorCode.VALIDATION_FAILED.getMessage(), errors));
    }
    @ExceptionHandler(DuplicatedException.class )
    public ResponseEntity<ApiResponse<List<String>>> handleDataDuplicatedException(DuplicatedException ex) {
        //List<String> errors = ex.getField().stream().map(error -> E ).toList()
        ApiResponse<List<String>> apiResponse = ApiResponse
                .error(ErrorCode.DATA_DUPLICATED.getCode(), ex.getMessage(), ex.getErrors());

        return ResponseEntity.status(ErrorCode.DATA_DUPLICATED.getHttpStatusCode()).body(apiResponse);
    }
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        ApiResponse<Void> response = ApiResponse.error(errorCode.getCode(), ex.getMessage(), null);
        return ResponseEntity.status(errorCode.getHttpStatusCode()).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handerRuntimeException(RuntimeException ex) {
        if (ex instanceof AccessDeniedException) {
            throw ex; //  trả lại cho Spring Security
        }
        ApiResponse<Void> response = ApiResponse.error(400, ex.getMessage(),null);
        return  ResponseEntity.status(400).body(response);
    }

//    @ExceptionHandler(AuthenticationException.class)
//    public ResponseEntity<ApiResponse<Object>> AuthenticationException(AuthenticationException ex) {
//        ApiResponse<Object> response = ApiResponse.error(401, ex.getMessage(),null);
//        return  ResponseEntity.badRequest().body(response);
//    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {

        ApiResponse<Void> response = ApiResponse.error(400,"Something went wrong",null);
        log.info(ex.getMessage(),ex);
        return  ResponseEntity.status(400).body(response);
                //ApiResponse.error(400, HttpStatus.INTERNAL_SERVER_ERROR.toString(),errors);
    }
}
