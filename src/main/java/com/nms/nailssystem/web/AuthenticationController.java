package com.nms.nailssystem.web;

import com.nms.nailssystem.configuration.exception.ResourceNotFoundException;
import com.nms.nailssystem.configuration.exception.UnauthorizedException;
import com.nms.nailssystem.configuration.jwt.auth.AuthenticationRequest;
import com.nms.nailssystem.configuration.jwt.auth.AuthenticationResponse;
import com.nms.nailssystem.domain.User;
import com.nms.nailssystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.stream.Collectors;

@RestController
public class AuthenticationController {

    @Autowired
    JwtEncoder encoder;

    @Autowired
    AuthenticationManager authenticationManager;

    /**
     * {
     * "username": "",
     * "password": ""
     * }
     *
     * @param authenticationRequest
     * @return
     * @throws ResourceNotFoundException
     */
    @PostMapping("/authenticate")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest) throws ResourceNotFoundException {
        String token;
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authenticationRequest.getUsername(), authenticationRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication); // set in context so that other process can use it.
            token = getToken(authentication);
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("Bad Credentials", "Incorrect username or password", null, null);
        }

        return ResponseEntity.ok(new AuthenticationResponse(authenticationRequest.getUsername(), token));
    }

//    /**
//     * {
//     * "firstName": "Vu",
//     * "lastName": "Tran",
//     * "username": "",
//     * "password":"",
//     * "roles" : "ADMIN"
//     * }
//     *
//     * @param user
//     * @return
//     * @throws DuplicateMemberException
//     */
//    @PostMapping("/register")
//    public User createUser(@RequestBody User user, @RequestBody Map data) throws DuplicateMemberException {
//        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
//            throw new ResourceAlreadyExists("Conflict", "The username " + user.getUsername() + " is existing.", null, null);
//        }
//        String number = Utils.generateActivationCode();
//        user.setActivationCode(number);
//        user.setPassword(passwordEncoder.encode(data.get("password") + ""));
//        User savedUser = userRepository.save(user);
//        eventPublisher.publishEvent(new UserRegistrationEvent(savedUser));
//        return savedUser;
//    }
//
//    /**
//     * {
//     * "token": "xxxxx"
//     * }
//     *
//     * @param user
//     * @return
//     * @throws DuplicateMemberException
//     */
//    @PostMapping("/verify-token")
//    public User verifyToken(@RequestBody User user) throws DuplicateMemberException {
//        String token = user.getToken();
//        if (StringUtils.hasLength(token)) {
//            if (jwtUtil.isTokenExpired(token)) {
//                throw new UnauthorizedException("Login", "Your login was expired. Please login again", null, null);
//            } else {
//                user.setUsername(jwtUtil.extractUsername(token));
//            }
//        } else {
//            throw new UnauthorizedException("Login", "Your login was expired. Please login again", null, null);
//        }
//        return user;
//    }


    @Autowired
    UserRepository userRepository;

    @GetMapping("/users/{userId}")
    public User getUser(@PathVariable Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Not Found", "UserId " + userId + " not found", null, null));
    }


//    @GetMapping("/")
//    public String hello(Authentication authentication) {
//        return "Hello, " + authentication.getName() + "!";
//    }

    @PostMapping("/token")
    public String getToken(Authentication authentication) {
        Instant now = Instant.now();
        long expiry = 36000L;
        // @formatter:off
        String scope = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("self")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiry))
                .subject(authentication.getName())
                .claim("scope", scope)
                .build();
        // @formatter:on
        return this.encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

}
