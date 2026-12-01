package com.logic.springjwt.security.services;

import com.logic.springjwt.DTO.SecurityDTO.LoginRequest;
import com.logic.springjwt.DTO.SecurityDTO.SignupRequest;
import com.logic.springjwt.ExceptionHandler.EmailNotVerifiedException;
import com.logic.springjwt.models.SecurityModel.RefreshToken;
import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.repository.Securityrepo.UserRepository;
import com.logic.springjwt.response.JwtResponse;
import com.logic.springjwt.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    private RefreshTokenService refreshTokenService;

    public String registerUser(SignupRequest signUpRequest) {
        if (userRepository.findUserByUsername(signUpRequest.getUsername()).isPresent()) {
            return "Error: Username is already taken!";
        }

        UserRole userRole;
        try {
            userRole = UserRole.parseCmsRole(signUpRequest.getRole() != null ? signUpRequest.getRole() : "MEDIA_OFFICER");
        } catch (IllegalArgumentException e) {
            userRole = UserRole.MEDIA_OFFICER;
        }

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setRole(userRole);
        user.setActive(signUpRequest.isActive());
        user.setMustChangePassword(false);
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);

        return "User registered successfully!";
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(), loginRequest.getPassword()));

        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        // Block sign-in if the user has not yet verified their official email address
        if (!userPrincipal.isEmailVerified()) {
            SecurityContextHolder.clearContext();
            throw new EmailNotVerifiedException();
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        boolean rememberDevice = loginRequest.isRememberDevice();
        String jwt = jwtUtils.generateJwtToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userPrincipal.getUserid(), rememberDevice);
        String refreshJwt = jwtUtils.generateRefreshJwtToken(
                userPrincipal.getUsername(),
                refreshToken.getToken(),
                rememberDevice
        );

        // Update lastLoginAt timestamp
        userRepository.findByUserId(userPrincipal.getUserid()).ifPresent(u -> {
            u.setLastLoginAt(LocalDateTime.now());
            userRepository.save(u);
        });

        List<String> roles = List.of(userPrincipal.getRoleName());

        return new JwtResponse(jwt,
                refreshJwt,
                userPrincipal.getUserid(),
                userPrincipal.getUsername(),
                userPrincipal.getFullName(),
                userPrincipal.getEmail(),
                roles,
                userPrincipal.isMustChangePassword(),
                userPrincipal.getPermissions());
    }
}