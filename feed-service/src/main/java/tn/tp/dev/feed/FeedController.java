package tn.tp.dev.feed;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;

import tn.tp.dev.feed.Dtos.EventView;

@RestController
@RequestMapping("/feed")
public class FeedController {

    private final FeedService service;

    public FeedController(FeedService service) {
        this.service = service;
    }

    // Liste reactive des evenements a venir
    @GetMapping("/events")
    public Flux<EventView> events() {
        return service.upcomingEvents();
    }

    // Flux temps reel (Server-Sent Events) : un instantane toutes les 5 secondes
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<List<EventView>> stream() {
        return Flux.interval(Duration.ZERO, Duration.ofSeconds(5))
                .concatMap(tick -> service.upcomingEvents().collectList());
    }
}
