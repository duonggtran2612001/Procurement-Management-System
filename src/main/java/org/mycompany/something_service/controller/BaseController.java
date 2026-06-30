package org.mycompany.something_service.controller;

import org.mycompany.something_service.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;

public abstract class BaseController {
    public <T> ResponseEntity<ApiResponse<T>> success(T result)
    {
        return ResponseEntity.status(200).body(ApiResponse.success(result));
    }
//    public <T> ApiResponse<T> failed(T result)
//    {
//         return ApiResponse.error(result);
//    }
}
