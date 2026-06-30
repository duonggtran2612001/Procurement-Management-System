package org.mycompany.something_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.dto.request.UserReq;
import org.mycompany.something_service.dto.response.UserRes;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.service.IUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping( value = "/api/v1/user")
@RequiredArgsConstructor
public class UserController extends BaseController{
    private final IUserService userService;


    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserRes>>> getListUser(
            @RequestParam(value = "search",required = false) String search,
            @RequestParam(value = "active",defaultValue = "true") Boolean active,
            @PageableDefault(page = 0,size=10,sort = "fullName") Pageable pageable
     ){
        return success(userService.index(search,active,pageable));
    }

    @GetMapping("/myinfo")
    public ResponseEntity<ApiResponse<UserRes>> getMyInfo(){
        return success(userService.getMyInfo());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserRes>> getUser(@PathVariable String id){
        //var auth =  SecurityContextHolder.getContext().getAuthentication();
        return success(userService.getInfo(UUID.fromString(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<String>> createUser(@Valid @RequestBody UserReq userReq){
        userService.create(userReq);
        return success(null );
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> updateUser(@PathVariable("id") Long id,@Valid @RequestBody UserReq userReq){
        userService.update(id, userReq);
        return success(null);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable("id") Long id){
        userService.delete(id);
        return success(null);
    }

}
