package com.recruitment.service;

import com.recruitment.config.JwtUtil;
import com.recruitment.dto.auth.AuthResponse;
import com.recruitment.dto.auth.LoginRequest;
import com.recruitment.dto.auth.RegisterRequest;
import com.recruitment.entity.CandidateProfile;
import com.recruitment.entity.EmployerProfile;
import com.recruitment.entity.User;
import com.recruitment.exception.CustomException;
import com.recruitment.repository.CandidateProfileRepository;
import com.recruitment.repository.EmployerProfileRepository;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new CustomException("Email already registered", HttpStatus.CONFLICT);
        }

        User.Role role = request.getRole() != null ? request.getRole() : User.Role.CANDIDATE;

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .enabled(true)
                .build();

        userRepository.save(user);

        // Create profile based on role
        if (role == User.Role.CANDIDATE) {
            CandidateProfile profile = CandidateProfile.builder().user(user).build();
            candidateProfileRepository.save(profile);
        } else if (role == User.Role.EMPLOYER) {
            EmployerProfile profile = EmployerProfile.builder().user(user).build();
            employerProfileRepository.save(profile);
        }

        String token = jwtUtil.generateToken(user);
        return new AuthResponse(token, user.getEmail(), user.getRole().name(), user.getId());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        String token = jwtUtil.generateToken(user);
        return new AuthResponse(token, user.getEmail(), user.getRole().name(), user.getId());
    }
}
