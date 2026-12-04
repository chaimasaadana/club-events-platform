package tn.tp.dev.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** Producteur Kafka : publie l'evenement "event-created". */
@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    public static final String TOPIC = "event-created";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public EventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    public void publishEventCreated(Event e) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("eventId", e.getId());
            payload.put("title", e.getTitle());
            payload.put("clubId", e.getClubId());
            payload.put("managerId", e.getManagerId());
            payload.put("date", String.valueOf(e.getDate()));
            String json = mapper.writeValueAsString(payload);
            kafka.send(TOPIC, String.valueOf(e.getId()), json);
            log.info("Evenement publie sur {} : {}", TOPIC, json);
        } catch (Exception ex) {
            // L'evenement est deja enregistre : on ne casse pas la requete si Kafka est indisponible
            log.error("Echec de publication Kafka : {}", ex.getMessage());
        }
    }
}
