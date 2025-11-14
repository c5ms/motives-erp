package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.common.user.User;
import com.motiveschina.erp.domain.common.user.UserRepository;
import com.motiveschina.erp.framework.security.Principal;
import com.motiveschina.erp.framework.security.PrincipalAuthenticationToken;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationProvider authenticationProvider;

    public Optional<User> authenticate(String username, String password) {
        return userRepository.findByUsername(username)
            .filter(theUser -> passwordEncoder.matches(password, theUser.getPassword()));
    }

    public Authentication authenticate(User user) {
        user.updateLastLoginTime();
        userRepository.save(user);

        var principal = new Principal(User.PRINCIPAL_TYPE, user.getUsername());
        var token = new PrincipalAuthenticationToken(principal, user.getPassword());
        return authenticationProvider.authenticate(token);
    }

}
