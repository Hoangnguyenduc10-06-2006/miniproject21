package re.miniproject_ss21_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import re.miniproject_ss21_service.exception.TokenRefreshException;
import re.miniproject_ss21_service.model.RefreshToken;
import re.miniproject_ss21_service.model.User;
import re.miniproject_ss21_service.payload.request.LoginRequest;
import re.miniproject_ss21_service.payload.request.TokenRefreshRequest;
import re.miniproject_ss21_service.payload.response.JwtResponse;
import re.miniproject_ss21_service.payload.response.MessageResponse;
import re.miniproject_ss21_service.payload.response.TokenRefreshResponse;
import re.miniproject_ss21_service.repository.UserRepository;
import re.miniproject_ss21_service.security.JwtUtils;
import re.miniproject_ss21_service.security.UserDetailsImpl;
import re.miniproject_ss21_service.service.BlacklistTokenService;
import re.miniproject_ss21_service.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import re.miniproject_ss21_service.payload.request.RegisterRequest;
import re.miniproject_ss21_service.model.Role;
import re.miniproject_ss21_service.repository.RoleRepository;
import java.util.HashSet;
import java.util.Set;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtils jwtUtils;
    private final BlacklistTokenService blacklistTokenService;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(authentication);

        // Log login success and token generation
        log.info("User {} login success", loginRequest.getUsername());
        log.info("Token generated for user {}", loginRequest.getUsername());

        String roles = jwtUtils.getRolesFromJwtToken(jwt);

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());
        log.info("Refresh token generated for user {}", userDetails.getUsername());

        return ResponseEntity.ok(new JwtResponse(
                jwt,
                "Bearer",
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles,
                refreshToken.getToken()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginAlias(@Valid @RequestBody LoginRequest loginRequest) {
        return authenticateUser(loginRequest);
    }

    @PostMapping("/refreshtoken")
    public ResponseEntity<?> refreshtoken(@Valid @RequestBody TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshToken -> {
                    refreshToken = refreshTokenService.verifyExpiration(refreshToken);
                    
                    if (refreshToken.getRevoked()) {
                        throw new TokenRefreshException(refreshToken.getToken(), "Refresh token was revoked");
                    }

                    User user = refreshToken.getUser();
                    String token = jwtUtils.generateJwtTokenFromUsername(user.getUsername(), user.getRoles());

                    return ResponseEntity.ok(new TokenRefreshResponse(token, refreshToken.getToken(), "Bearer"));
                })
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken, "Refresh token is not in database!"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAlias(@Valid @RequestBody TokenRefreshRequest request) {
        return refreshtoken(request);
    }

    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser(HttpServletRequest request) {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getId();
        
        // Blacklist the access token
        String jwt = parseJwt(request);
        if (jwt != null) {
            Date expirationDate = jwtUtils.getExpirationFromJwtToken(jwt);
            blacklistTokenService.blacklistToken(jwt, expirationDate, userId);
        }
        
        // Revoke refresh tokens
        refreshTokenService.deleteByUserId(userId);
        log.info("Logout success for user id {}", userId);
        return ResponseEntity.ok(new MessageResponse("Log out successful!"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutAlias(HttpServletRequest request) {
        return logoutUser(request);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));

        Set<Role> roles = new HashSet<>();
        if (registerRequest.getRoles() == null || registerRequest.getRoles().isEmpty()) {
            // default role PATIENT
            Role r = roleRepository.findByRoleName("PATIENT").orElseGet(() -> {
                Role newRole = new Role();
                newRole.setRoleName("PATIENT");
                return roleRepository.save(newRole);
            });
            roles.add(r);
        } else {
            for (String roleName : registerRequest.getRoles()) {
                String normalized = roleName.startsWith("ROLE_") ? roleName : roleName.toUpperCase();
                Role r = roleRepository.findByRoleName(normalized).orElseGet(() -> {
                    Role newRole = new Role();
                    // store as provided (uppercased)
                    newRole.setRoleName(normalized);
                    return roleRepository.save(newRole);
                });
                roles.add(r);
            }
        }

        user.setRoles(roles);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }

    @PostMapping("/admin/revoke-user-tokens/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> revokeUserTokens(@PathVariable Long userId) {
        // Revoke all refresh tokens for the user
        refreshTokenService.revokeAllRefreshTokensByUserId(userId);
        
        // Delete all blacklist tokens for the user (cleanup)
        blacklistTokenService.deleteByUserId(userId);
        
        // Note: Active access tokens cannot be directly revoked without knowing them
        // The blacklist will be checked on each request in AuthTokenFilter
        // To fully revoke access tokens, the user should be disabled or tokens should be blacklisted individually
        return ResponseEntity.ok(new MessageResponse("All tokens revoked for user " + userId));
    }
}
