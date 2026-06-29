package com.techducat.ibedc.service;

import com.techducat.ibedc.model.AppUser;
import com.techducat.ibedc.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AgentServiceImplTest {

    @Autowired AgentService agentService;
    @Autowired AppUserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void seed() {
        AppUser user = new AppUser();
        user.setUserName("test.agent");
        user.setPasswordHash(passwordEncoder.encode("secret123"));
        user.setStatus("ENABLED");
        user.setRoles(Set.of("ROLE_AGENT"));
        userRepository.save(user);
    }

    @Test
    void login_validCredentials_returnsToken() {
        var response = agentService.login("test.agent", "secret123");
        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getUserId()).isNotNull();
    }

    @Test
    void login_wrongPassword_throwsSecurityException() {
        assertThatThrownBy(() -> agentService.login("test.agent", "wrong"))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void login_unknownUser_throwsEntityNotFound() {
        assertThatThrownBy(() -> agentService.login("nobody", "pass"))
                .isInstanceOf(jakarta.persistence.EntityNotFoundException.class);
    }
}
