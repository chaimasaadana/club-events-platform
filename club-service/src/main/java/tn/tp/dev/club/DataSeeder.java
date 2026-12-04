package tn.tp.dev.club;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    // Club de demo, gere par manager1 (id 2 dans auth-service)
    @Bean
    CommandLineRunner seedClubs(ClubRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Club(null, "Club Robotique",
                        "Ateliers de robotique et d'electronique", 2L, true));
            }
        };
    }
}
