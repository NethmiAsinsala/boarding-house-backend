package com.bhms.security;

import com.bhms.user.RoleName;
import com.bhms.user.UserAccount;
import com.bhms.user.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BootstrapOwnerInitializer implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(BootstrapOwnerInitializer.class);

    private final BootstrapOwnerProperties properties;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public BootstrapOwnerInitializer(
            BootstrapOwnerProperties properties,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.properties = properties;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!properties.enabled()) {
            return;
        }

        if (userAccountRepository.existsByUsernameIgnoreCase(properties.username())) {
            return;
        }

        UserAccount ownerAccount = new UserAccount(
                properties.username().trim().toLowerCase(),
                passwordEncoder.encode(properties.password()),
                properties.fullName().trim(),
                RoleName.OWNER,
                true
        );

        userAccountRepository.save(ownerAccount);
        LOGGER.warn("A bootstrap Owner account was created. Change its default password before real use.");
    }
}
