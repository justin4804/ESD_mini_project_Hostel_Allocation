package com.esd.hostel.controller;

import com.esd.hostel.dto.CurrentUserResponse;
import com.esd.hostel.security.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** The React app calls this on startup: 200 = logged in (with role), 401 = not logged in. */
    @GetMapping("/me")
    public CurrentUserResponse me(@AuthenticationPrincipal OidcUser user) {
        String role = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse(Role.USER.name());
        return new CurrentUserResponse(user.getEmail(), user.getFullName(), role);
    }
}
