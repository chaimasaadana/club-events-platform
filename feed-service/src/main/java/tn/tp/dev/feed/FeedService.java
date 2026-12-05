package tn.tp.dev.feed;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Comparator;

import tn.tp.dev.feed.Dtos.ClubDto;
import tn.tp.dev.feed.Dtos.EventDto;
import tn.tp.dev.feed.Dtos.EventView;

@Service
public class FeedService {

    private final WebClient client;

    public FeedService(WebClient.Builder builder) {
        this.client = builder.build();
    }

    /** Evenements a venir, tries par date, enrichis avec le nom du club (non bloquant). */
    public Flux<EventView> upcomingEvents() {
        return client.get()
                .uri("http://event-service/events")
                .retrieve()
                .bodyToFlux(EventDto.class)
                .filter(e -> e.date() != null && e.date().isAfter(LocalDateTime.now()))
                .sort(Comparator.comparing(EventDto::date))
                .concatMap(e -> clubName(e.clubId())
                        .map(name -> new EventView(e.id(), e.title(), e.location(),
                                e.date(), e.capacity(), name)));
    }

    private Mono<String> clubName(Long clubId) {
        return client.get()
                .uri("http://club-service/clubs/{id}", clubId)
                .retrieve()
                .bodyToMono(ClubDto.class)
                .map(ClubDto::name)
                .onErrorReturn("Club inconnu");
    }
}
