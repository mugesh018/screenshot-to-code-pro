package com.screenshot2code.service;

import com.screenshot2code.dto.AuthDtos.*;
import com.screenshot2code.repository.AppUserRepository;
import com.screenshot2code.security.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    @Test void registerReturnsToken(){
        var repo=Mockito.mock(AppUserRepository.class);
        Mockito.when(repo.existsByEmailIgnoreCase("a@b.com")).thenReturn(false);
        Mockito.when(repo.save(Mockito.any())).thenAnswer(i->i.getArgument(0));
        var service=new AuthService(repo,new BCryptPasswordEncoder(),new JwtService("12345678901234567890123456789012",3600000));
        var r=service.register(new RegisterRequest("Alex","a@b.com","password123"));
        assertNotNull(r.token()); assertEquals("a@b.com",r.email());
    }
}
