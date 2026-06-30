package org.mycompany.something_service.service.Impl;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


import org.mycompany.something_service.entity.Role;
import org.mycompany.something_service.entity.User;

import org.mycompany.something_service.entity.UserRole;
import org.mycompany.something_service.repository.IUserRoleRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

@Slf4j
@Service
@RequiredArgsConstructor

public class JWTService {
    @Value("${jwt.secret-key}")
    private String secretKey ;

    private final IUserRoleRepo userRoleRepo;

    private String scopBuilder(User user){
        StringJoiner joiner = new StringJoiner(" ");
        Set<Role> roles = userRoleRepo.findRolesByUser(user);
        if (!CollectionUtils.isEmpty(roles)){
            roles.forEach(role->joiner.add(role.getRole()));
        }
        log.info(joiner.toString());
        return joiner.toString();
    }

    public String generateRefreshToken(User user) {
        Date exp_date = new Date(Instant.now().plus(30, ChronoUnit.DAYS).toEpochMilli());
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId().toString())
                .claim("type", "refresh")
                .issuer("AuthenService")
                .issueTime(new Date())
                .expirationTime( exp_date )
                .claim("scope", scopBuilder(user))
                .build();
        Payload payload = new Payload(claimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign( new MACSigner(secretKey.getBytes()));
        } catch (JOSEException e) {
            log.error("Cannot sign refresh token");
            throw new RuntimeException(e);
        }
        return jwsObject.serialize();
    }

    public String generateAccessToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId().toString())
                .claim("type", "access")
                .issuer("AuthenService")
                .issueTime(new Date())
                .expirationTime( new Date(Instant.now().plus(10, ChronoUnit.MINUTES).toEpochMilli()))
                .claim("scope", scopBuilder(user))
                .build();
        Payload payload = new Payload(claimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);
        try {

            jwsObject.sign( new MACSigner(secretKey.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot sign access token");
            throw new RuntimeException(e);
        }
    }



//    public boolean validateRefreshToken(String refreshToken) throws ParseException, JOSEException {
//        // check xem token này có đầy đủ thành phần chưa
//        SignedJWT  signedJWT = SignedJWT.parse(refreshToken);
//
//        Date expirationTime =  signedJWT.getJWTClaimsSet().getExpirationTime();
//        if (expirationTime.before(new Date()) ) {
//            return false;
//        }
//        return signedJWT.verify( new MACVerifier(secretKey));
//        // check signature
//
//
//
//    }


}
