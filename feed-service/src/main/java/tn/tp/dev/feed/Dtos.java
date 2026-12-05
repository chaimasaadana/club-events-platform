package tn.tp.dev.feed;

import java.time.LocalDateTime;

public final class Dtos {

    private Dtos() {
    }

    // Reponses des autres services
    public record EventDto(Long id, String title, String location, LocalDateTime date,
                           int capacity, Long clubId) {}

    public record ClubDto(Long id, String name) {}

    // Ce que le feed renvoie : evenement + nom du club
    public record EventView(Long id, String title, String location, LocalDateTime date,
                            int capacity, String clubName) {}
}
