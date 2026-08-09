package com.mahakal.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.mahakal.dao.UserDao;
import com.mahakal.entities.AccountStatus;
import com.mahakal.entities.Gender;
import com.mahakal.entities.UserEntity;
import com.mahakal.entities.UserRole;

@Component
public class SuperAdminSeeder implements CommandLineRunner {

    @Autowired private UserDao userDao;
    @Autowired private PasswordEncoder passwordEncoder;

    @Value("${app.super-admin.email}") private String email;
    @Value("${app.super-admin.password}") private String password;
    @Value("${app.super-admin.firstName}") private String firstName;
    @Value("${app.super-admin.lastName}") private String lastName;

    @Override
    public void run(String... args) {
        if (userDao.existsByEmail(email)) {
            return; // already seeded — don't recreate on every restart
        }

        UserEntity superAdmin = new UserEntity();
        superAdmin.setFirstName(firstName);
        superAdmin.setLastName(lastName);
        superAdmin.setEmail(email);
        superAdmin.setPassword(passwordEncoder.encode(password));
        superAdmin.setMobileNo("9999999999");
        superAdmin.setGender(Gender.OTHER);
        superAdmin.setUserRole(UserRole.SUPER_ADMIN);
        superAdmin.setAccountStatus(AccountStatus.APPROVED);

        userDao.save(superAdmin);
        System.out.println("Super admin seeded: " + email);
    }
}