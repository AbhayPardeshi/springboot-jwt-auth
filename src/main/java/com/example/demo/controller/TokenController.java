package com.example.demo.controller;

import com.example.demo.entities.RefreshToken;
import com.example.demo.request.AuthRequestDTO;
import com.example.demo.request.RefreshTokenRequestDTO;
import com.example.demo.response.JwtResponseDTO;
import com.example.demo.service.JwtService;
import com.example.demo.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class TokenController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("auth/v1/login")
    public ResponseEntity<JwtResponseDTO> authenticateAndGetToken(@RequestBody AuthRequestDTO authRequestDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequestDTO.getUsername(), authRequestDTO.getPassword())
            );

            // optional but useful: make authentication available to this request
            // SecurityContextHolder.getContext().setAuthentication(authentication);

            // ensure refreshTokenService.createRefreshToken updates or returns existing token
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(authRequestDTO.getUsername());

            // generate JWT once and reuse
            String jwtToken = jwtService.GenerateToken(authRequestDTO.getUsername());

            JwtResponseDTO response = JwtResponseDTO.builder()
                    .accessToken(jwtToken)             // access token (JWT)
                    .refreshToken(refreshToken.getToken()) // use correct field name in DTO
                    .build();

            return ResponseEntity.ok(response);

        } catch (AuthenticationException ex) {
            // bad credentials / user not found / locked / etc.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(null); // or body(Map.of("error", "Invalid credentials"))
        } catch (DataIntegrityViolationException ex) {
            // optional: if refresh token insert fails due to unique constraint, handle gracefully
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
        } catch (Exception ex) {
            // fallback
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    @PostMapping("auth/v1/refreshToken")
    public JwtResponseDTO refreshToken(@RequestBody RefreshTokenRequestDTO refreshTokenRequestDTO){
        return refreshTokenService.findByToken(refreshTokenRequestDTO.getToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUserInfo)
                .map(userInfo -> {
                    String accessToken = jwtService.GenerateToken(userInfo.getUsername());
                    return JwtResponseDTO.builder()
                            .accessToken(accessToken)
                            .refreshToken(refreshTokenRequestDTO.getToken()).build();
                }).orElseThrow(() ->new RuntimeException("Refresh Token is not in DB..!!"));
    }
}
