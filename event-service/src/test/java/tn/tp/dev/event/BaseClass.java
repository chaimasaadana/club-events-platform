package tn.tp.dev.event;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.when;

/** Classe de base des tests generes a partir du contrat. */
@SpringBootTest
@AutoConfigureMockMvc
public class BaseClass {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    EventRepository eventRepository;

    @BeforeEach
    public void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        Event e = new Event();
        e.setId(1L);
        e.setTitle("Hackathon");
        e.setDescription("Hackathon de 24h");
        e.setLocation("Amphi A");
        e.setDate(LocalDateTime.of(2026, 12, 20, 18, 0));
        e.setCapacity(50);
        e.setClubId(1L);
        e.setManagerId(2L);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(e));
    }
}
