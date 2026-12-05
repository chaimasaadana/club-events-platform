package tn.tp.dev.registration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** Producteur Kafka : "registration-created" et "registration-cancelled". */
@Component
public class RegistrationPublisher {

    private static final Logger log = LoggerFactory.getLogger(RegistrationPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public RegistrationPublisher(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    public void publish(String topic, Registration r) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("registrationId", r.getId());
            payload.put("eventId", r.getEventId());
            payload.put("eventTitle", r.getEventTitle());
            payload.put("userId", r.getUserId());
            payload.put("managerId", r.getManagerId());
            String json = mapper.writeValueAsString(payload);
            kafka.send(topic, String.valueOf(r.getEventId()), json);
            log.info("Message publie sur {} : {}", topic, json);
        } catch (Exception ex) {
            log.error("Echec de publication Kafka : {}", ex.getMessage());
        }
    }
}
