package tn.tp.dev.registration;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByEventIdAndUserIdAndStatus(Long eventId, Long userId, String status);

    long countByEventIdAndStatus(Long eventId, String status);

    List<Registration> findByUserId(Long userId);
}
