package com.ClubWie.Events;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepo extends JpaRepository<Event, Long> {
    List<Event> findByTitleContainingIgnoreCaseOrderByDateAsc(String title);

    List<Event> findByDateGreaterThanEqualAndDateLessThanOrderByDateAsc(LocalDateTime from, LocalDateTime to);
}
