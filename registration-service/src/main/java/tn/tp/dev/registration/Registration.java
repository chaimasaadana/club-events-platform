package tn.tp.dev.registration;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long eventId;

    private String eventTitle;  // copie du titre pour les notifications

    private Long managerId;     // responsable de l'evenement (a notifier)

    private Long userId;        // etudiant inscrit

    private String status;      // CONFIRMED | CANCELLED

    private LocalDateTime createdAt;
}
