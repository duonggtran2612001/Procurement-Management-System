package org.mycompany.something_service.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mycompany.something_service.dto.response.ApiResponse;
import org.mycompany.something_service.service.IVerificationTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/account-verification")
@RequiredArgsConstructor
public class VerificationTokenController extends BaseController{
    private final IVerificationTokenService verificationTokenService;
    //receive verification request
    @GetMapping
    public ResponseEntity<ApiResponse<String>> verifyToken(@RequestParam("token") String token){
        verificationTokenService.verifyToken(UUID.fromString(token));
        return success("Account is verified");
    }
    @PostMapping("/resend")
    public ResponseEntity<ApiResponse<String>> resendVerification(@Valid @RequestBody String email){
        verificationTokenService.resendVerification(email);
        return  success("Verification has been sent");
    }
}
