package tn.tp.dev.event;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataSeeder {

    // Evenement de demo dans le club 1 (Club Robotique), gere par l'utilisateur 2
    @Bean
    CommandLineRunner seedEvents(EventRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Event(null, "Journee Portes Ouvertes Robotique",
                        "Demonstrations et ateliers", "Amphi A",
                        LocalDateTime.now().plusDays(10), 30, 1L, 2L));
            }
        };
    }
}
