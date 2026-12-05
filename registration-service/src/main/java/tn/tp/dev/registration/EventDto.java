package tn.tp.dev.registration;

/** Ce que registration-service attend d'event-service (voir le contrat). */
public record EventDto(Long id, String title, int capacity, Long clubId, Long managerId) {
}
