package tn.tp.dev.notification;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Cree les topics au demarrage (le consommateur peut ainsi demarrer avant les producteurs). */
@Configuration
public class KafkaTopicsConfig {

    @Bean
    NewTopic eventCreatedTopic() {
        return TopicBuilder.name("event-created").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic registrationCreatedTopic() {
        return TopicBuilder.name("registration-created").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic registrationCancelledTopic() {
        return TopicBuilder.name("registration-cancelled").partitions(1).replicas(1).build();
    }
}
