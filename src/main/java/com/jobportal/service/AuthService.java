package com.jobportal.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.AuthResponse;
import com.jobportal.dto.LoginRequest;
import com.jobportal.dto.RegisterRequest;
import com.jobportal.dto.UserResponse;
import com.jobportal.entity.Company;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.enums.RecruiterStatus;
import com.jobportal.enums.RoleName;
import com.jobportal.exception.AuthenticationFailedException;
import com.jobportal.exception.BusinessRuleException;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ForbiddenActionException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.RoleRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid email or password";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.role() == RoleName.ROLE_ADMIN) {
            throw new ForbiddenActionException("Admin accounts cannot be created through registration");
        }

        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        Role role = roleRepository.findByName(request.role())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.role()));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(role);
        user.setEnabled(true);

        if (request.role() == RoleName.ROLE_RECRUITER) {
            user.setCompany(createCompany(request.companyName()));
            user.setRecruiterStatus(RecruiterStatus.PENDING);
        }

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationFailedException(INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new AuthenticationFailedException(INVALID_CREDENTIALS);
        }
        if (!user.isEnabled()) {
            throw new ForbiddenActionException("Your account has been blocked. Contact support");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().getName().name());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs() / 1000, UserResponse.from(user));
    }

    private Company createCompany(String companyName) {
        if (companyName == null || companyName.isBlank()) {
            throw new BusinessRuleException("Company name is required for recruiters");
        }
        String name = companyName.trim();
        if (companyRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("A company with this name already exists");
        }
        Company company = new Company();
        company.setName(name);
        return companyRepository.save(company);
    }
}