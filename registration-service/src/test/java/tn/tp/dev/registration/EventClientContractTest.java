package tn.tp.dev.registration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test cote consommateur : event-service n'est PAS demarre, c'est le stub genere
 * par event-service (mvn clean install) qui repond sur le port 8090.
 */
@SpringBootTest(properties = {
        "event-service.url=http://localhost:8090",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.cloud.loadbalancer.enabled=false"
})
@AutoConfigureStubRunner(
        ids = "tn.tp.dev:event-service:+:stubs:8090",
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
class EventClientContractTest {

    @Autowired
    private EventClient eventClient;

    @Test
    void shouldReturnStubbedEvent() {
        EventDto event = eventClient.findById(1L).orElseThrow();
        assertEquals("Hackathon", event.title());
        assertEquals(50, event.capacity());
        assertEquals(1L, event.clubId());
    }

    @Test
    void shouldReturnEmptyForUnknownEvent() {
        assertTrue(eventClient.findById(999L).isEmpty());
    }
}
