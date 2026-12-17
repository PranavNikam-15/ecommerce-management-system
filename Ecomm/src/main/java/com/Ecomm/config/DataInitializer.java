package com.Ecomm.config;

import com.Ecomm.model.Role;
import com.Ecomm.model.User;
import com.Ecomm.repo.RoleRepo;
import com.Ecomm.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepo roleRepo;
    private final UserRepo userRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {

        Role userRole = roleRepo.findByName("ROLE_USER")
             .orElseGet(() ->
                 roleRepo.save(new Role(null, "ROLE_USER"))
             );

        Role adminRole = roleRepo.findByName("ROLE_ADMIN")
             .orElseGet(() ->
                  roleRepo.save(new Role(null, "ROLE_ADMIN"))
             );

        if(!userRepo.existsByEmail("admin@gmail.com")) {

            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@gmail.com");

            admin.setPassword(encoder.encode("Admin123!"));
            admin.getRoles().addAll(Set.of(userRole, adminRole));
            userRepo.save(admin);
        }
    }
}