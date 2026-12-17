package com.screenshot2code.service;

import com.screenshot2code.dto.AuthDtos.*;
import com.screenshot2code.exception.ApiException;
import com.screenshot2code.model.AppUser;
import com.screenshot2code.repository.AppUserRepository;
import com.screenshot2code.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(AppUserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    public AuthResponse register(RegisterRequest req){ if(users.existsByEmailIgnoreCase(req.email())) throw new ApiException(HttpStatus.CONFLICT,"An account with this email already exists."); AppUser u=new AppUser();u.setName(req.name().trim());u.setEmail(req.email().trim().toLowerCase());u.setPasswordHash(encoder.encode(req.password()));users.save(u);return new AuthResponse(jwt.generate(u.getEmail()),u.getName(),u.getEmail()); }
    public AuthResponse login(LoginRequest req){ AppUser u=users.findByEmailIgnoreCase(req.email()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password.")); if(!encoder.matches(req.password(),u.getPasswordHash())) throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password."); return new AuthResponse(jwt.generate(u.getEmail()),u.getName(),u.getEmail()); }
}
