package org.mycompany.something_service.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.service.IAuthenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {
    private final CustomOAuth2SuccessHandler customOAuth2SuccessHandler;

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                //.authorizeHttpRequests(authorizeRequests -> authorizeRequests.anyRequest().permitAll());
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        .requestMatchers("/api/v1/rbac/**").authenticated()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        //.requestMatchers("/login/**").permitAll()
                        .requestMatchers("/api/v1/account-verification/**").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/v1/user/myinfo").authenticated()
                        .requestMatchers("/api/v1/user/**").hasAnyAuthority("SCOPE_Admin")
                        .requestMatchers("/api/v1/test/**").authenticated()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwtConfigurer -> jwtConfigurer
                        .decoder(jwtDecoder()))
                    .accessDeniedHandler(this::CustomAccessDeniedHandler))
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(customOAuth2SuccessHandler)
                        );

        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }


    // tại sao phải override decoder : do ko phải authen server nên phải tự định nghĩa encoder kéo theo decoder
    // ( nếu encode theo 3rth party thì sẽ có default decoder (có thể ko cần override))
    @Bean
    JwtDecoder jwtDecoder(){

        SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HS512");
        NimbusJwtDecoder decoder =  NimbusJwtDecoder
                .withSecretKey(secretKeySpec)
                //phải có thêm field này , dính chưởng 1 lần (tuturial bảo ko cần cũng dc ?? :D ??)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
        //spring có default validator và được auto implement khi decode, nhưng có thêm additional validator
        // thì phải gọi ra và add vào thêm
        OAuth2TokenValidator<Jwt> accessTypeValidator = jwt -> {
            String type = jwt.getClaim("type");
            if (!type.equals("access")) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN));
                //throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_TOKEN);
            }
            return OAuth2TokenValidatorResult.success();
        };

        OAuth2TokenValidator<Jwt> defaultValidator =
                JwtValidators.createDefault();

        OAuth2TokenValidator<Jwt> validator =

                new DelegatingOAuth2TokenValidator<>(defaultValidator, accessTypeValidator);
        decoder.setJwtValidator(validator);

        return decoder;
    }


    private void CustomAccessDeniedHandler(HttpServletRequest request,
                           HttpServletResponse response,
                           AccessDeniedException ex) throws IOException {

            response.setStatus(ErrorCode.FORBIDDEN.getCode());
            response.setContentType("application/json");
            var apiResponse = ApiResponse.error(ErrorCode.FORBIDDEN.getCode(), ErrorCode.FORBIDDEN.getMessage(), null);
            new ObjectMapper().writeValue(response.getOutputStream(), apiResponse);
        }
    }