package com.aispringmanager.auth;

import com.aispringmanager.audit.AuditLogService;
import com.aispringmanager.security.AuthorizationMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final AuditLogService auditLogService;
    private final AuthorizationMapper authorizationMapper;

    public AuthService(AuthMapper authMapper, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
            AuditLogService auditLogService, AuthorizationMapper authorizationMapper) {
        this.authMapper = authMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.auditLogService = auditLogService;
        this.authorizationMapper = authorizationMapper;
    }

    public LoginResponse login(LoginRequest request) {
        AuthRecord user = authMapper.findForLogin(request.account());
        // 对不存在、停用或密码错误的账号返回相同错误，避免泄露账号状态。
        if (user == null || !user.enabled() || !passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plus(1, ChronoUnit.HOURS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ai-spring-manager")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(Long.toString(user.id()))
                .claim("account", user.account())
                .claim("name", user.name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        auditLogService.recordLogin(user.name(), user.account());
        return new LoginResponse(token, "Bearer", expiresAt,
                profile(user.id(), user.account(), user.name()));
    }

    public LoginResponse.AuthenticatedUser currentUser(String subject) {
        try {
            long userId = Long.parseLong(subject);
            if (authorizationMapper.countEnabledUser(userId) == 0) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号已停用，请重新登录");
            }
            AuthRecord user = authMapper.findForLoginById(userId);
            if (user == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号不存在，请重新登录");
            }
            return profile(user.id(), user.account(), user.name());
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录状态无效");
        }
    }

    private LoginResponse.AuthenticatedUser profile(long userId, String account, String name) {
        return new LoginResponse.AuthenticatedUser(userId, account, name,
                authorizationMapper.findRoles(userId), authorizationMapper.findPermissionCodes(userId));
    }

    public void createCredential(long userId, String rawPassword) {
        authMapper.insertCredential(userId, passwordEncoder.encode(rawPassword));
    }

    public static class InvalidCredentialsException extends RuntimeException {
    }
}
