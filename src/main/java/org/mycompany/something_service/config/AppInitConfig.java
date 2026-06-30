package org.mycompany.something_service.config;

import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.entity.Role;
import org.mycompany.something_service.entity.User;
import org.mycompany.something_service.entity.UserRole;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.repository.IRoleRepo;
import org.mycompany.something_service.repository.IUserRepo;
import org.mycompany.something_service.repository.IUserRoleRepo;
import org.mycompany.something_service.service.IUserService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class AppInitConfig {
    private final IUserService userService;


    @Bean
    ApplicationRunner init() {
        return args -> {
            userService.AdminInit();
        };
    }
}
