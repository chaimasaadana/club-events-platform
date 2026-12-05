package tn.tp.dev.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("select n from Notification n where n.userId = :uid or n.userId is null order by n.createdAt desc")
    List<Notification> findForUser(@Param("uid") Long uid);
}
