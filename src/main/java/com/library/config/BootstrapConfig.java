package com.library.config;

import com.library.branch.entity.Branch;
import com.library.branch.repository.BranchRepository;
import com.library.common.entity.Role;
import com.library.user.entity.User;
import com.library.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
@Slf4j
public class BootstrapConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.manager-email}")
    private String adminEmail;

    @Value("${app.bootstrap.manager-password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        log.info("Checking database initialization...");

        if (branchRepository.count() == 0) {
            Branch defaultBranch = Branch.builder()
                    .name("Main Library")
                    .address("123 Library St, Booksville")
                    .build();
            branchRepository.save(defaultBranch);
            log.info("Created Default Branch");
        }

        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .name("System Manager")
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.MANAGER)
                    .permissions(new HashSet<>()) // Will add flexible permissions later if needed
                    .build();
            userRepository.save(admin);
            log.info("Created Initial Manager Account: {}", adminEmail);
        }
    }
}