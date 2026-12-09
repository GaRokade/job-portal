//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNotEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.util.Optional;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import com.jobportal.dto.LoginRequest;
//import com.jobportal.dto.RegisterRequest;
//import com.jobportal.dto.UserResponse;
//import com.jobportal.entity.Role;
//import com.jobportal.entity.User;
//import com.jobportal.enums.RoleName;
//import com.jobportal.exception.AuthenticationFailedException;
//import com.jobportal.exception.DuplicateResourceException;
//import com.jobportal.exception.ForbiddenActionException;
//import com.jobportal.repository.CompanyRepository;
//import com.jobportal.repository.RoleRepository;
//import com.jobportal.repository.UserRepository;
//
//@ExtendWith(MockitoExtension.class)
//class AuthServiceTests {
//
//    @Mock private UserRepository userRepository;
//    @Mock private RoleRepository roleRepository;
//    @Mock private CompanyRepository companyRepository;
//    @Mock private PasswordEncoder passwordEncoder;
//
//    @InjectMocks
//    private AuthService authService;
//
//    private User existingUser(boolean enabled) {
//        Role role = new Role();
//        role.setName(RoleName.ROLE_CANDIDATE);
//        User user = new User();
//        user.setEmail("asha@test.com");
//        user.setPassword("STORED_HASH");
//        user.setEnabled(enabled);
//        user.setRole(role);
//        return user;
//    }
//
//    @Test
//    void shouldStoreHashedPasswordNotRawPassword() {
//        Role role = new Role();
//        role.setName(RoleName.ROLE_CANDIDATE);
//        when(userRepository.existsByEmail("asha@test.com")).thenReturn(false);
//        when(roleRepository.findByName(RoleName.ROLE_CANDIDATE)).thenReturn(Optional.of(role));
//        when(passwordEncoder.encode("Passw0rd")).thenReturn("HASHED");
//        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
//
//        RegisterRequest request = new RegisterRequest(
//                "Asha", "Asha@Test.com", "Passw0rd", null, RoleName.ROLE_CANDIDATE, null);
//        UserResponse response = authService.register(request);
//
//        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
//        verify(userRepository).save(captor.capture());
//        assertEquals("HASHED", captor.getValue().getPassword());
//        assertNotEquals("Passw0rd", captor.getValue().getPassword());
//        assertEquals("asha@test.com", response.email());
//    }
//
//    @Test
//    void shouldRejectDuplicateEmail() {
//        when(userRepository.existsByEmail("asha@test.com")).thenReturn(true);
//
//        RegisterRequest request = new RegisterRequest(
//                "Asha", "asha@test.com", "Passw0rd", null, RoleName.ROLE_CANDIDATE, null);
//
//        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
//        verify(userRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldRejectAdminRegistration() {
//        RegisterRequest request = new RegisterRequest(
//                "Evil", "evil@test.com", "Passw0rd", null, RoleName.ROLE_ADMIN, null);
//
//        assertThrows(ForbiddenActionException.class, () -> authService.register(request));
//        verify(userRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldFailLoginForUnknownEmail() {
//        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
//
//        assertThrows(AuthenticationFailedException.class,
//                () -> authService.login(new LoginRequest("nobody@test.com", "x")));
//    }
//
//    @Test
//    void shouldFailLoginForWrongPassword() {
//        when(userRepository.findByEmail("asha@test.com")).thenReturn(Optional.of(existingUser(true)));
//        when(passwordEncoder.matches("wrong", "STORED_HASH")).thenReturn(false);
//
//        assertThrows(AuthenticationFailedException.class,
//                () -> authService.login(new LoginRequest("asha@test.com", "wrong")));
//    }
//
//    @Test
//    void shouldRejectLoginForBlockedUser() {
//        when(userRepository.findByEmail("asha@test.com")).thenReturn(Optional.of(existingUser(false)));
//        when(passwordEncoder.matches("Passw0rd", "STORED_HASH")).thenReturn(true);
//
//        assertThrows(ForbiddenActionException.class,
//                () -> authService.login(new LoginRequest("asha@test.com", "Passw0rd")));
//    }
//}