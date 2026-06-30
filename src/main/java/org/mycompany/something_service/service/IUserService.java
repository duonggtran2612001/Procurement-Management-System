package org.mycompany.something_service.service;



import org.mycompany.something_service.dto.request.UserReq;
import org.mycompany.something_service.dto.response.UserRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface IUserService {
    void create(UserReq userReq);
    void update(Long id, UserReq userReq);
    void delete(Long id);
    Page<UserRes> index(String search,Boolean verified,Pageable pageable);
    UserRes getInfo(UUID id);
    UserRes getMyInfo();
    void AdminInit();

}
