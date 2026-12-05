package tn.tp.dev.registration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public EventClient eventClient(RestTemplate restTemplate,
                                   @Value("${event-service.url}") String eventServiceUrl) {
        return new EventClient(restTemplate, eventServiceUrl);
    }
}
