package org.test.bai3.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.test.bai3.modal.dto.LogoutAllRequest;
import org.test.bai3.modal.dto.LogoutRequest;
import org.test.bai3.service.RefreshTokenService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestBody LogoutRequest request
    ) {

        refreshTokenService.logoutCurrentDevice(
                request.getUserId(),
                request.getDeviceId()
        );

        return ResponseEntity.ok(
                "Logout current device success"
        );
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<String> logoutAllDevices(
            @RequestBody LogoutAllRequest request
    ) {

        refreshTokenService.logoutAllDevices(
                request.getUserId()
        );

        return ResponseEntity.ok(
                "Logout all devices success"
        );
    }
}
