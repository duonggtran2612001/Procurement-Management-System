package org.mycompany.something_service.service.Impl;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mycompany.something_service.dto.Event.RegisteredEvent;
import org.mycompany.something_service.dto.OAuth2Profile;
import org.mycompany.something_service.dto.request.RegisterReq;
import org.mycompany.something_service.dto.request.UserLogIn;
import org.mycompany.something_service.dto.response.LoginRes;
import org.mycompany.something_service.entity.RefreshToken;
import org.mycompany.something_service.entity.User;
import org.mycompany.something_service.enums.OAuth2Provider;
import org.mycompany.something_service.exception.AppException;
import org.mycompany.something_service.enums.ErrorCode;
import org.mycompany.something_service.exception.DuplicatedException;
import org.mycompany.something_service.mapper.IUserMapper;
import org.mycompany.something_service.repository.IRefreshTokenRepo;
import org.mycompany.something_service.repository.IUserRepo;
import org.mycompany.something_service.service.IAuthenService;
import org.mycompany.something_service.service.IRbacService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import static java.util.Objects.hash;


@Slf4j
@Service
@RequiredArgsConstructor

public class AuthenService implements IAuthenService {
    private final IUserRepo userRepo;
    private final IUserMapper userMapper;
    // authenticationManager default của spring security (ko custom config)
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final HttpServletRequest request;
    private final IRefreshTokenRepo refreshTokenRepo;
    private final IRbacService rbacService;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public void register(RegisterReq req) {
        List<String> fields = new ArrayList<>();

        if (userRepo.existsByEmail(req.email())) {
            fields.add("email");
        }

        if (userRepo.existsByPhone(req.phone())) {
            fields.add("phone");
        }

        if (!fields.isEmpty()) {
            throw new DuplicatedException(ErrorCode.DATA_DUPLICATED, fields);
        }


        User user = userMapper.RegisterReqToEntity(req);
        user.setUserId(UUID.randomUUID());
        user.setVerified(false);
        user.setPassWord(passwordEncoder.encode(req.passWord()));
        user.setOAuth2Provider(OAuth2Provider.LOCAL);
        userRepo.save(user);
        rbacService.InitRoleUser(user);

        eventPublisher.publishEvent(new RegisteredEvent(user.getId(),user.getEmail()));
    }
    public void testListener(){
        eventPublisher.publishEvent(new RegisteredEvent(952L,"duonggtran2612001@gmail.com"));
    }

    private OAuth2Profile extractProfile(String provider, OAuth2User oAuth2User) {
        return switch (provider) {
            case "google" -> {
                String email = oAuth2User.getAttribute("email");
                Boolean emailVerified = oAuth2User.getAttribute("email_verified");
                if (email == null || Boolean.FALSE.equals(emailVerified)) {
                    throw new AppException(ErrorCode.UNAUTHORIZED, "Google email not verified");
                }
                yield new OAuth2Profile(OAuth2Provider.GOOGLE, oAuth2User.getAttribute("sub"), email, oAuth2User.getAttribute("name"));
            }
            case "microsoft" -> {
                String email = oAuth2User.getAttribute("email");
                if (email == null) {
                    email = oAuth2User.getAttribute("mail");
                }
                if (email == null) {
                    throw new AppException(ErrorCode.UNAUTHORIZED, "Microsoft account has no valid email");
                }
                yield new OAuth2Profile(OAuth2Provider.MICROSOFT, oAuth2User.getAttribute("oid"), email, oAuth2User.getAttribute("name"));
            }
            default -> throw new AppException(ErrorCode.UNAUTHORIZED, null);
        };
    }
    @Override
    public LoginRes handleOAuth2LoginSuccess(String provider,OAuth2User oAuth2User) {
        OAuth2Profile profile = extractProfile(provider, oAuth2User);

        try {
            User user = userRepo.findByEmailAndVerifiedTrue(profile.email()).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND, "User"));
            String refreshToken = jwtService.generateRefreshToken(user);
            LocalDateTime expireDate = LocalDateTime.now().plusDays(7);
            RefreshToken token = RefreshToken.builder()
                    .refreshToken(hash(refreshToken))
                    .deviceInfo(request.getRemoteAddr())
                    .expireDate(expireDate)
                    .revoked(false)
                    .userId(user.getId())
                    .createdDate(LocalDateTime.now())
                    .build();
            refreshTokenRepo.save(token);
            return LoginRes.builder()
                    .accessToken(jwtService.generateAccessToken(user))
                    .refreshToken(refreshToken)
                    .expireTime(expireDate)
                    .build();
        }catch (DisabledException ex) {
            throw new AppException(ErrorCode.UNVERIFIED, null);
        } catch (AuthenticationException e) {
            throw new AppException(ErrorCode.UNAUTHORIZED, null);
        }
    }

    @Transactional
    @Override
    public void handleOAuth2RegisterSuccess(String provider, OAuth2User oAuth2User) {
        OAuth2Profile profile = extractProfile(provider, oAuth2User);
        if (userRepo.existsByEmail(profile.email())) {
           throw new AppException(ErrorCode.DATA_DUPLICATED,"Account");
        }
        OAuth2Provider oAuth2provider= OAuth2Provider.LOCAL;
        User user = User.builder()
                .fullName(profile.name())
                .email(profile.email())
                .userId(UUID.randomUUID())
                .verified(true)
                .oAuth2Provider(profile.provider())
                .build();

        userRepo.save(user);
        rbacService.InitRoleUser(user);
    }


    @Override
    public LoginRes login(UserLogIn userLogIn) {
        try {
            UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(userLogIn.email(), userLogIn.password());
            Authentication auth = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
            User user = (User) auth.getPrincipal();

            String refreshToken = jwtService.generateRefreshToken(user);
            LocalDateTime expireDate = LocalDateTime.now().plusDays(7);
            RefreshToken token = RefreshToken.builder()
                    .refreshToken(hash(refreshToken))
                    .deviceInfo(request.getRemoteAddr())
                    .expireDate(expireDate)
                    .revoked(false)
                    .userId(user.getId())
                    .createdDate(LocalDateTime.now())
                    .build();
            refreshTokenRepo.save(token);
            return LoginRes.builder()
                    .accessToken(jwtService.generateAccessToken(user))
                    .refreshToken(refreshToken)
                    .expireTime(expireDate)
                    .build();
        } catch (DisabledException ex) {
            throw new AppException(ErrorCode.UNVERIFIED, null);
        } catch (AuthenticationException e) {
            throw new AppException(ErrorCode.UNAUTHORIZED, null);
        }

//        User user = userRepo.findByEmail(userLogIn.email()).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,"Email"));
//        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//        return passwordEncoder.matches(userLogIn.password(), user.getPassword());

    }

    @Override
    public void logout() {
        String refreshTokenFromCookie = Arrays.stream(request.getCookies())
                .filter(c -> "refreshToken".equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN, null));

        RefreshToken token = refreshTokenRepo.findByRefreshToken(hash(refreshTokenFromCookie))
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN, null));
        if(token.isRevoked()  && token.getRevokeType().equals("rotate" ) ){
            return;
        }
        token.setRevoked(true);
        token.setRevokeType("logout");
        refreshTokenRepo.save(token);
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {

    }

    @Override
    public void forgotPassword(String email) {

    }

    @Transactional
    @Override
    public LoginRes refreshAccessToken() {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            throw new  AppException(ErrorCode.INVALID_TOKEN, null) ;
        }
        String refreshTokenFromCookie = Arrays.stream(cookies)
                .filter(c -> "refreshToken".equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN,null));

        RefreshToken token = refreshTokenRepo.findByRefreshToken(hash(refreshTokenFromCookie))
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN,null));
        if(token.isRevoked() && token.getRevokeType().equals("reuse detected")) {
            //handleAttackDetector(token);
            throw new AppException(ErrorCode.INVALID_TOKEN,null);
        }
        // case refresh sau khi đã logout hoặc token hết hạn -> cần login
        if((token.isRevoked() && token.getRevokeType().equals("logout")) || token.getExpireDate().isBefore(LocalDateTime.now())){
            throw new  AppException(ErrorCode.INVALID_TOKEN,null);
        }

        // detecting attack: nếu client dùng token revoked và implement cơ chế revokeAllUserToken
        if (token.isRevoked() && token.getRevokeType().equals("rotate")) {
            //attack detected ??
            // revoke all token của user này
            // cchưa nghĩ ra hướng xử lý cho double request vì đây ko phải attack
            refreshTokenRepo.revokeAllByUserId(token.getUserId());
            log.warn("attack detected for user {}", token.getUserId());
            throw new AppException(ErrorCode.INVALID_TOKEN,null);

        }


        User user = userRepo.findById(token.getUserId()).orElseThrow(()
                -> new AppException(ErrorCode.NOT_FOUND,"Token invalid, user"));


        token.setRevoked(true);
        token.setRevokeType("rotate");
        refreshTokenRepo.save(token);

        String newRefreshToken =  jwtService.generateRefreshToken(user);
        LocalDateTime candidateExpiry = LocalDateTime.now().plusDays(7);
        LocalDateTime maxExpiry = token.getCreatedDate().plusDays(30);
        LocalDateTime newExpiry =
                candidateExpiry.isBefore(maxExpiry)
                        ? candidateExpiry
                        : maxExpiry;

        RefreshToken newToken = RefreshToken.builder()
                .refreshToken(hash(newRefreshToken))
                .expireDate(newExpiry )
                .deviceInfo(token.getDeviceInfo())
                .revoked(false)
                .userId(token.getUserId())
                .createdDate(token.getCreatedDate())
                .build();
        refreshTokenRepo.save(newToken);
        return LoginRes.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(newRefreshToken)
                .expireTime(newExpiry)
                .build();
    }


        // cần check thêm deivce info trc khi issue token để cover case bị tấn công

}

