package com.rupa.complianceai.service.impl;

import com.rupa.complianceai.dto.AuthRequest;
import com.rupa.complianceai.dto.AuthResponse;
import com.rupa.complianceai.model.User;
import com.rupa.complianceai.repository.UserRepository;
import com.rupa.complianceai.service.AuthService;
import com.rupa.complianceai.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(AuthRequest request) {

        // 1) Authenticate username/password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2) Load the user from DB
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3) Generate Token
        String jwt = jwtService.generateToken(user);

        // 4) Return token
        return new AuthResponse(jwt);
    }
}
