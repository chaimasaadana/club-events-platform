package tn.tp.dev.notification;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Consommateur Kafka : transforme les evenements metier en notifications. */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final NotificationRepository repo;
    private final ObjectMapper mapper;

    public NotificationListener(NotificationRepository repo, ObjectMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "event-created")
    public void onEventCreated(String message) {
        JsonNode n = parse(message);
        if (n == null) return;
        // userId = null : visible par tous les utilisateurs
        save(null, "Nouvel evenement : " + n.path("title").asText());
    }

    @KafkaListener(topics = "registration-created")
    public void onRegistrationCreated(String message) {
        JsonNode n = parse(message);
        if (n == null) return;
        String title = n.path("eventTitle").asText();
        save(n.path("userId").asLong(), "Votre inscription a \"" + title + "\" est confirmee");
        if (n.hasNonNull("managerId")) {
            save(n.path("managerId").asLong(), "Nouvelle inscription a \"" + title + "\"");
        }
    }

    @KafkaListener(topics = "registration-cancelled")
    public void onRegistrationCancelled(String message) {
        JsonNode n = parse(message);
        if (n == null) return;
        String title = n.path("eventTitle").asText();
        save(n.path("userId").asLong(), "Votre inscription a \"" + title + "\" a ete annulee");
        if (n.hasNonNull("managerId")) {
            save(n.path("managerId").asLong(), "Une inscription a \"" + title + "\" a ete annulee");
        }
    }

    private void save(Long userId, String text) {
        repo.save(new Notification(null, userId, text, LocalDateTime.now()));
        log.info("NOTIFICATION [user={}] {}", userId == null ? "tous" : userId, text);
    }

    private JsonNode parse(String message) {
        try {
            return mapper.readTree(message);
        } catch (Exception e) {
            log.error("Message Kafka invalide : {}", message);
            return null;
        }
    }
}
