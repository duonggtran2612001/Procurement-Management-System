package org.mycompany.something_service.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        String timestamp,
        int code,
        String message,
        T result,
        T error,
        String path) {
    public static <T> ApiResponse<T> success(T result) {
        String path  = ServletUriComponentsBuilder.fromCurrentRequest().build().toUriString();
        return new ApiResponse<>(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),200,"success",result,null,path);
    }
    public static <T> ApiResponse<T> error(int code,String message,T error) {
        String path  = ServletUriComponentsBuilder.fromCurrentRequest().build().toUriString();
        return new ApiResponse<>(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),code,message,null, error,path);
    }
}
