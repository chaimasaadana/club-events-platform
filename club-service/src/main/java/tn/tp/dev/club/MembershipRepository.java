package tn.tp.dev.club;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
    boolean existsByClubIdAndUserId(Long clubId, Long userId);

    List<Membership> findByClubId(Long clubId);
}
