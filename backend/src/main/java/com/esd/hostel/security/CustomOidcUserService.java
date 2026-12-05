package com.esd.hostel.security;

import com.esd.hostel.entity.Employee;
import com.esd.hostel.repository.EmployeeRepository;
import com.esd.hostel.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Runs right after Google authenticates the person. Google only proves WHO they are (email);
 * this class decides WHAT they may do by looking the email up in our own tables:
 *
 *   Employee in the Estate department  -> ROLE_ADMIN
 *   Student                            -> ROLE_USER
 *   Employee in any other department   -> login rejected (not_authorized)
 *   Unknown email                      -> login rejected (account_not_registered)
 */
@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final EmployeeRepository employeeRepository;
    private final StudentRepository studentRepository;

    @Value("${app.admin-department:Estate}")
    private String adminDepartment;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser google = super.loadUser(userRequest);

        String email = google.getEmail();
        if (email == null || !Boolean.TRUE.equals(google.getEmailVerified())) {
            throw reject("email_not_verified", "Your Google account email is missing or not verified.");
        }

        Role role = resolveRole(email);
        return new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority(role.authority())),
                google.getIdToken(),
                google.getUserInfo());
    }

    private Role resolveRole(String email) {
        Optional<Employee> employee = employeeRepository.findByEmailWithDepartment(email);
        if (employee.isPresent()) {
            if (adminDepartment.equalsIgnoreCase(employee.get().getDepartment().getName())) {
                return Role.ADMIN;
            }
            throw reject("not_authorized", "Only Estate employees and students can use this application.");
        }
        if (studentRepository.findByEmailIgnoreCase(email).isPresent()) {
            return Role.USER;
        }
        throw reject("account_not_registered", "The account " + email + " is not registered in the system.");
    }

    private static OAuth2AuthenticationException reject(String code, String message) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, message, null), message);
    }
}
