package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.LoginRequest;
import com.proyectoGraduacionV20.backend.dto.request.UserCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.AuthUserResponse;
import com.proyectoGraduacionV20.backend.jwt.JwtService;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import com.proyectoGraduacionV20.backend.repository.UserRepository;
import com.proyectoGraduacionV20.backend.service.AuthService;
import com.proyectoGraduacionV20.backend.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String ACCESS_COOKIE = "access_token";
    private static final String REFRESH_COOKIE = "refresh_token";

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtService jwtService;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;
    private final boolean cookieSecure;
    private final String sameSite;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            UserService userService,
            JwtService jwtService,
            @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs,
            @Value("${app.cookie.secure:false}") boolean cookieSecure,
            @Value("${app.cookie.same-site:Lax}") String sameSite
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtService = jwtService;
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
        this.cookieSecure = cookieSecure;
        this.sameSite = sameSite;
    }

    @Override
    public AuthUserResponse register(UserCreateRequestDTO request, HttpServletResponse response) {
        var created = userService.create(request);
        UserEntity user = userRepository.findById(created.getId())
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Usuario no encontrado tras el registro"));

        issueTokenCookies(user.getUsername(), response);
        return toResponse(user);
    }

    @Override
    public AuthUserResponse login(LoginRequest request, HttpServletResponse response) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(UNAUTHORIZED, "Credenciales inválidas");
        }

        UserEntity user = getUserByUsername(request.username());
        issueTokenCookies(user.getUsername(), response);
        return toResponse(user);
    }

    @Override
    public AuthUserResponse refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = extractCookie(request, REFRESH_COOKIE);
        if (refreshToken == null || !jwtService.isTokenValid(refreshToken, JwtService.TokenType.REFRESH)) {
            clearTokenCookies(response);
            throw new ResponseStatusException(UNAUTHORIZED, "Refresh token inválido o expirado");
        }

        String username = jwtService.extractUsername(refreshToken);
        if (username == null || username.isBlank()) {
            clearTokenCookies(response);
            throw new ResponseStatusException(UNAUTHORIZED, "Refresh token sin sujeto válido");
        }

        UUID jti = jwtService.extractJti(refreshToken);
        if (jti == null) {
            clearTokenCookies(response);
            throw new ResponseStatusException(UNAUTHORIZED, "Refresh token sin identificador");
        }

        // TODO: verificar en repositorio que jti exista, no esté revocado ni usado, y marcarlo revocado al rotar.
        UserEntity user = getUserByUsername(username);

        issueTokenCookies(user.getUsername(), response);
        return toResponse(user);
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        clearTokenCookies(response);
    }

    @Override
    public AuthUserResponse me(String username) {
        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(UNAUTHORIZED, "No autenticado");
        }
        return toResponse(getUserByUsername(username));
    }

    private void issueTokenCookies(String username, HttpServletResponse response) {
        String accessToken = jwtService.generateAccessToken(username);
        String refreshToken = jwtService.generateRefreshToken(username, UUID.randomUUID());

        ResponseCookie accessCookie = ResponseCookie.from(ACCESS_COOKIE, accessToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(Duration.ofMillis(accessExpirationMs))
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from(REFRESH_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(sameSite)
                .path("/api/auth")
                .maxAge(Duration.ofMillis(refreshExpirationMs))
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    private void clearTokenCookies(HttpServletResponse response) {
        ResponseCookie clearAccess = ResponseCookie.from(ACCESS_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(Duration.ZERO)
                .build();

        ResponseCookie clearRefresh = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(sameSite)
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, clearAccess.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, clearRefresh.toString());
    }

    private String extractCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                String value = cookie.getValue();
                return (value != null && !value.isBlank()) ? value : null;
            }
        }
        return null;
    }

    private UserEntity getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Usuario no encontrado"));
    }

    private AuthUserResponse toResponse(UserEntity user) {
        Set<String> roles = user.getRoles().stream()
                .map(RoleEntity::getRole)
                .filter(r -> r != null)
                .map(Enum::name)
                .collect(Collectors.toSet());

        return new AuthUserResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getSurname(),
                user.getEmail(),
                roles
        );
    }
}