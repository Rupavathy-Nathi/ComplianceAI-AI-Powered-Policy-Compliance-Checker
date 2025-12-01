package com.rupa.complianceai.service;

import com.rupa.complianceai.dto.AuthRequest;
import com.rupa.complianceai.dto.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);
}
