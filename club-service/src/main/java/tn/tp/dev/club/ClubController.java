package tn.tp.dev.club;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/clubs")
public class ClubController {

    public record ClubRequest(String name, String description) {}

    private final ClubRepository clubs;
    private final MembershipRepository memberships;

    public ClubController(ClubRepository clubs, MembershipRepository memberships) {
        this.clubs = clubs;
        this.memberships = memberships;
    }

    // Liste des clubs approuves
    @GetMapping
    public List<Club> approvedClubs() {
        return clubs.findByApprovedTrue();
    }

    // Clubs en attente de validation (ADMIN)
    @GetMapping("/pending")
    public List<Club> pending(@RequestHeader(value = "X-User-Role", required = false) String role) {
        Roles.require(role, "ADMIN");
        return clubs.findByApprovedFalse();
    }

    // Utilise aussi par event-service et feed-service
    @GetMapping("/{id}")
    public Club get(@PathVariable Long id) {
        return clubs.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Club introuvable"));
    }

    // Un CLUB_MANAGER propose un club (non approuve au depart)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Club create(@RequestHeader(value = "X-User-Role", required = false) String role,
                       @RequestHeader(value = "X-User-Id", required = false) Long userId,
                       @RequestBody ClubRequest req) {
        Roles.require(role, "CLUB_MANAGER");
        if (req.name() == null || req.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom du club est obligatoire");
        }
        return clubs.save(new Club(null, req.name(), req.description(), userId, false));
    }

    // Un ADMIN approuve le club
    @PutMapping("/{id}/approve")
    public Club approve(@RequestHeader(value = "X-User-Role", required = false) String role,
                        @PathVariable Long id) {
        Roles.require(role, "ADMIN");
        Club club = get(id);
        club.setApproved(true);
        return clubs.save(club);
    }

    // Un STUDENT rejoint un club approuve
    @PostMapping("/{id}/join")
    @ResponseStatus(HttpStatus.CREATED)
    public Membership join(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @RequestHeader(value = "X-User-Id", required = false) Long userId,
                           @PathVariable Long id) {
        Roles.require(role, "STUDENT");
        Club club = get(id);
        if (!club.isApproved()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce club n'est pas encore approuve");
        }
        if (memberships.existsByClubIdAndUserId(id, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Deja membre de ce club");
        }
        return memberships.save(new Membership(null, id, userId));
    }

    // Membres : ADMIN ou responsable du club
    @GetMapping("/{id}/members")
    public List<Membership> members(@RequestHeader(value = "X-User-Role", required = false) String role,
                                    @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                    @PathVariable Long id) {
        Roles.require(role, "ADMIN", "CLUB_MANAGER");
        Club club = get(id);
        if ("CLUB_MANAGER".equals(role) && !club.getManagerId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce n'est pas votre club");
        }
        return memberships.findByClubId(id);
    }
}
