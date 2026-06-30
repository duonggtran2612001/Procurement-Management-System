package org.mycompany.something_service.service.Impl;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.dto.request.UserReq;
import org.mycompany.something_service.dto.request.UserRoleReq;
import org.mycompany.something_service.dto.response.UserRes;
import org.mycompany.something_service.entity.User;
import org.mycompany.something_service.enums.OAuth2Provider;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.exception.DuplicatedException;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.mapper.IUserMapper;
import org.mycompany.something_service.repository.IUserRepo;
import org.mycompany.something_service.repository.specifications.UserSpecification;
import org.mycompany.something_service.service.IRbacService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor // anotation này thì ko cần phải tạo constructor khi inject
public class UserService implements org.mycompany.something_service.service.IUserService {
    //inject vô (sử dụng constructor injection)
    private final IUserRepo userRepo;
    private final IUserMapper userMapper;
    private final IRbacService rbacService;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public void create(UserReq userReq) {

        List<String> fields = new ArrayList<>();

        if (userRepo.existsByEmail(userReq.email())) {
            fields.add("email");
        }

        if (userRepo.existsByPhone(userReq.phone())) {
            fields.add("phone");
        }

        if (!fields.isEmpty()) {
            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED, fields);
        }

        User user = userMapper.toEntity(userReq);
        user.setUserId(UUID.randomUUID());
        user.setVerified(true);
        user.setPassWord(passwordEncoder.encode(userReq.password()));
        user.setOAuth2Provider(OAuth2Provider.LOCAL);

        try {
            userRepo.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new DataIntegrityViolationException(ex.getMessage());
        }
        rbacService.grantUserRole(new UserRoleReq(user.getId(), userReq.role()));

    }

    @Override
    public void update(Long id, UserReq userReq) {
        User user = userRepo.findById(id).orElseThrow(()-> new AppException(ErrorCode.NOT_FOUND,"User"));
//        if(user==null){
//            throw new IllegalArgumentException("User not found");
//        }
        //cách 1 : set giá trị cho User đã tìm thấy
        user.setFullName(userReq.fullName());
        user.setPhone(userReq.phone());
        // cách 2 : dùng mapper để gán giá trị cho User đã tìm thấy (phải viết hàm cho interface mapper và dùng @MappingTarget)
        // xong gọi mapper : userMapper.updateUserFromReq(userReq, user);
        userRepo.save(user);
    }

    @Override
    public void delete(Long id) {
        if (!userRepo.existsById(id)) {
            throw new AppException(ErrorCode.NOT_FOUND,"User");
        }else{
             userRepo.deleteById(id);
        }
    }

    @Override
    public Page<UserRes> index(String search,Boolean verified,Pageable  pageable) {
        Page<Long> ids = userRepo.findAll(UserSpecification.filterUser(search,verified), pageable)
                .map(User::getId);
        List<User> users = userRepo.findAllWithRoles(ids.getContent());
        List<UserRes> content = users.stream()
                .map(user -> new UserRes(
                        user.getUserId().toString(),
                        user.getFullName(),
                        user.getPhone(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRoles(),
                        user.getVerified()
                ))
                .toList();

        return new PageImpl<>(
                content,
                pageable,
                ids.getTotalElements()
        );
    }


    public UserRes getInfo(UUID id) {
        User user = userRepo.findByUserId(id).orElseThrow(()-> new AppException(ErrorCode.NOT_FOUND,"User"));
        return userMapper.toResponse(user);
    }

    public UserRes getMyInfo() {
        //log.info(SecurityContextHolder.getContext().getAuthentication().getName());
        User user = userRepo.findById(Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName()))
                .orElseThrow(()-> new AppException(ErrorCode.NOT_FOUND,"User"));
        return userMapper.toResponse(user);
    }

    @Transactional
    public void AdminInit() {
        User admin = userRepo.findByEmail("admin@gmail.com")
                .orElseGet(() -> userRepo.save(
                        User.builder()
                                .email("admin@gmail.com")
                                .passWord(passwordEncoder.encode("123123"))
                                .fullName("Admin")
                                .phone("123456789")
                                .userName("admin")
                                .verified(true)
                                .userId(UUID.randomUUID())
                                .oAuth2Provider(OAuth2Provider.LOCAL)
                                .build()
                ));
        rbacService.InitRoleAdmin(admin);
    }
}
