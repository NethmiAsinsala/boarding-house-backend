package com.bhms.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAllUsers() {
        return userAccountRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedUsername = request.username().trim().toLowerCase();

        if (userAccountRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new DuplicateUsernameException(normalizedUsername);
        }

        UserAccount userAccount = new UserAccount(
                normalizedUsername,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                request.role(),
                true
        );

        UserAccount savedUser = userAccountRepository.save(userAccount);
        return UserResponse.from(savedUser);
    }
}
