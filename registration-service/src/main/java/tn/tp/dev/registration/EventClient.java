package tn.tp.dev.registration;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/** Client REST vers event-service (consommateur du contrat). */
public class EventClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public EventClient(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public Optional<EventDto> findById(Long id) {
        try {
            return Optional.ofNullable(restTemplate.getForObject(baseUrl + "/events/{id}", EventDto.class, id));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }
}
