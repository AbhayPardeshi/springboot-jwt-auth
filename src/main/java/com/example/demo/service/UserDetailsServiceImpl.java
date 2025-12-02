package com.example.demo.service;

import com.example.demo.entities.UserInfo;
import com.example.demo.model.UserInfoDto;
import com.example.demo.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Component
@AllArgsConstructor
@Data
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;


    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {

        log.debug("Entering in loadUserByUsername Method...");
        UserInfo user = userRepository.findByUsername(username);
        if(user == null){
            log.error("Username not found: " + username);
            throw new UsernameNotFoundException("could not found user..!!");
        }
        log.info("User Authenticated Successfully..!!!");
        return new CustomUserDetails(user);
    }

    public UserInfo checkIfUserAlreadyExist(UserInfoDto userInfoDto){
        return userRepository.findByUsername(userInfoDto.getUsername());
    }

    public UserInfo signupUser(UserInfoDto userInfoDto){
        // TODO
        // an util to check if the user password and email i.e. checks on email and password
        //        ValidationUtil.validateUserAttributes(userInfoDto);

        // this will give a hashed password
        userInfoDto.setPassword(passwordEncoder.encode(userInfoDto.getPassword()));

        // check if user exists
        if (userRepository.findByUsername(userInfoDto.getUsername()) != null) {
            // user exists → throw exception instead of returning false
            throw new RuntimeException("User already exists");
        }

        // create new user
        String userId = UUID.randomUUID().toString();
        UserInfo newUser = new UserInfo(
                userId,
                userInfoDto.getUsername(),
                userInfoDto.getPassword(),
                new HashSet<>()
        );

        // pushEventToQueue

        // save and return the saved entity
        return userRepository.save(newUser);

    }
}
