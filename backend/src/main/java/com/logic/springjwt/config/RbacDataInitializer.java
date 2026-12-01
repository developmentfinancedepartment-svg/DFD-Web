package com.logic.springjwt.config;

import com.logic.springjwt.models.SecurityModel.User;
import com.logic.springjwt.models.SecurityModel.UserRole;
import com.logic.springjwt.repository.Securityrepo.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Ensures the primary 'admin' account always holds SUPER_ADMIN with mustChangePassword=false,
 * and smoothly normalizes legacy ROLE_SUPERADMIN / ROLE_ADMIN enum values on startup.
 */
@Component
public class RbacDataInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(RbacDataInitializer.class);

    private final UserRepository userRepository;

    public RbacDataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            Iterable<User> allUsers = userRepository.findAll();
            for (User user : allUsers) {
                boolean changed = false;

                if ("admin".equalsIgnoreCase(user.getUsername())) {
                    if (user.getRole() != UserRole.SUPER_ADMIN) {
                        user.setRole(UserRole.SUPER_ADMIN);
                        changed = true;
                    }
                    if (user.isMustChangePassword()) {
                        user.setMustChangePassword(false);
                        changed = true;
                    }
                    if (!user.isActive()) {
                        user.setActive(true);
                        changed = true;
                    }
                    if (user.getFullName() == null || user.getFullName().isBlank()) {
                        user.setFullName("System Super Administrator");
                        changed = true;
                    }
                } else if (user.getRole() != null && user.getRole() != user.getRole().canonical()) {
                    user.setRole(user.getRole().canonical());
                    changed = true;
                }

                if (user.getCreatedAt() == null) {
                    user.setCreatedAt(LocalDateTime.now());
                    changed = true;
                }

                if (changed) {
                    userRepository.save(user);
                    LOGGER.info("RBAC startup migration updated user '{}' -> role={}, mustChangePassword={}",
                            user.getUsername(), user.getRole(), user.isMustChangePassword());
                }
            }
        } catch (Exception e) {
            LOGGER.warn("RBAC startup migration skipped or encountered an error: {}", e.getMessage());
        }
    }
}
