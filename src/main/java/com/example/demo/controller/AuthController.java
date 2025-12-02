package com.example.demo.controller;


import com.example.demo.entities.UserInfo;
import com.example.demo.model.UserInfoDto;
import com.example.demo.service.JwtService;
import com.example.demo.service.RefreshTokenService;
import com.example.demo.service.UserDetailsServiceImpl;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@AllArgsConstructor
@RestController
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @PostMapping("auth/v1/signup")
    // @RequestBody UserInfoDto userInfoDto - converts the JSON in the string into this java object
    // this conversion will be done by Jackson ObjectMapper
    public ResponseEntity SignUp(@RequestBody UserInfoDto userInfoDto){
        try{
            UserInfo userCreated = userDetailsService.signupUser(userInfoDto);

        // this is optional but a good practice
            URI location = ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path("/auth/v1/users/{id}")
                    .buildAndExpand(userCreated.getUserId())
                    .toUri();

            return ResponseEntity.created(location)
                    .body(Map.of("userId", userCreated.getUserId(), "message", "User registered"));


            // we will not create refresh and jwt token when user signups
//            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userInfoDto.getUsername());
//            String jwtToken = jwtService.GenerateToken(userInfoDto.getUsername());

        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception ex){
            return new ResponseEntity<>("Exception in User Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
