package tn.tp.dev.event;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    public record EventRequest(String title, String description, String location,
                               LocalDateTime date, int capacity, Long clubId) {}

    // Reponse de club-service
    public record ClubDto(Long id, String name, Long managerId, boolean approved) {}

    private final EventRepository repo;
    private final RestTemplate restTemplate;
    private final EventPublisher publisher;

    public EventController(EventRepository repo, RestTemplate restTemplate, EventPublisher publisher) {
        this.repo = repo;
        this.restTemplate = restTemplate;
        this.publisher = publisher;
    }

    @GetMapping
    public List<Event> all() {
        return repo.findAll();
    }

    // Endpoint couvert par le contrat Spring Cloud Contract (consomme par registration-service)
    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evenement introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@RequestHeader(value = "X-User-Role", required = false) String role,
                        @RequestHeader(value = "X-User-Id", required = false) Long userId,
                        @RequestBody EventRequest req) {
        Roles.require(role, "CLUB_MANAGER");
        if (req.title() == null || req.title().isBlank() || req.capacity() <= 0
                || req.date() == null || req.clubId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "title, date, capacity (>0) et clubId sont obligatoires");
        }

        // Appel synchrone a club-service pour verifier le club et son responsable
        ClubDto club;
        try {
            club = restTemplate.getForObject("http://club-service/clubs/{id}", ClubDto.class, req.clubId());
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Club introuvable");
        }
        if (club == null || !club.approved()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le club n'est pas approuve");
        }
        if (userId == null || !userId.equals(club.managerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne gerez pas ce club");
        }

        Event saved = repo.save(new Event(null, req.title(), req.description(), req.location(),
                req.date(), req.capacity(), req.clubId(), userId));
        publisher.publishEventCreated(saved);
        return saved;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = "X-User-Role", required = false) String role,
                       @RequestHeader(value = "X-User-Id", required = false) Long userId,
                       @PathVariable Long id) {
        Roles.require(role, "CLUB_MANAGER", "ADMIN");
        Event event = get(id);
        if ("CLUB_MANAGER".equals(role) && !event.getManagerId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce n'est pas votre evenement");
        }
        repo.delete(event);
    }
}
