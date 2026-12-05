package tn.tp.dev.club;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findByApprovedTrue();

    List<Club> findByApprovedFalse();
}
