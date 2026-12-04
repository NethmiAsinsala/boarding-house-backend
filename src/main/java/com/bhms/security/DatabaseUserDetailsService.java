package com.bhms.security;

import com.bhms.entity.UserAccount;
import com.bhms.repository.UserAccountRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public DatabaseUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount userAccount = userAccountRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User account was not found."));

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(
                "ROLE_" + userAccount.getRole().name()
        );

        return new User(
                userAccount.getUsername(),
                userAccount.getPasswordHash(),
                userAccount.isActive(),
                true,
                true,
                true,
                List.of(authority)
        );
    }
}
