package tn.tp.dev.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AuthConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Comptes de demo (ids generes : admin=1, manager1=2, student1=3)
    @Bean
    CommandLineRunner seedUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new AppUser(null, "admin", encoder.encode("admin123"), "admin@club.tn", "ADMIN"));
                repo.save(new AppUser(null, "manager1", encoder.encode("manager123"), "manager1@club.tn", "CLUB_MANAGER"));
                repo.save(new AppUser(null, "student1", encoder.encode("student123"), "student1@club.tn", "STUDENT"));
            }
        };
    }
}
