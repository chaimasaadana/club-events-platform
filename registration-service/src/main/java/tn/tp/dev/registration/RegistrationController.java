package tn.tp.dev.registration;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/registrations")
public class RegistrationController {

    public record RegistrationRequest(Long eventId) {}

    private final RegistrationRepository repo;
    private final EventClient eventClient;
    private final RegistrationPublisher publisher;

    public RegistrationController(RegistrationRepository repo, EventClient eventClient,
                                  RegistrationPublisher publisher) {
        this.repo = repo;
        this.eventClient = eventClient;
        this.publisher = publisher;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Registration register(@RequestHeader(value = "X-User-Role", required = false) String role,
                                 @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                 @RequestBody RegistrationRequest req) {
        Roles.require(role, "STUDENT");
        if (req.eventId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "eventId obligatoire");
        }

        // Appel REST a event-service (contrat teste avec Spring Cloud Contract)
        EventDto event = eventClient.findById(req.eventId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evenement introuvable"));

        if (repo.existsByEventIdAndUserIdAndStatus(event.id(), userId, "CONFIRMED")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous etes deja inscrit a cet evenement");
        }
        if (repo.countByEventIdAndStatus(event.id(), "CONFIRMED") >= event.capacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Evenement complet");
        }

        Registration saved = repo.save(new Registration(null, event.id(), event.title(),
                event.managerId(), userId, "CONFIRMED", LocalDateTime.now()));
        publisher.publish("registration-created", saved);
        return saved;
    }

    @DeleteMapping("/{id}")
    public Registration cancel(@RequestHeader(value = "X-User-Role", required = false) String role,
                               @RequestHeader(value = "X-User-Id", required = false) Long userId,
                               @PathVariable Long id) {
        Roles.require(role, "STUDENT");
        Registration r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscription introuvable"));
        if (!r.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce n'est pas votre inscription");
        }
        if ("CANCELLED".equals(r.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inscription deja annulee");
        }
        r.setStatus("CANCELLED");
        Registration saved = repo.save(r);
        publisher.publish("registration-cancelled", saved);
        return saved;
    }

    @GetMapping("/me")
    public List<Registration> mine(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non authentifie");
        }
        return repo.findByUserId(userId);
    }
}
