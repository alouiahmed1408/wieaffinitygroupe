package com.ClubWie.Actualities;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActualityRepo extends JpaRepository<Actuality, Long> {
    List<Actuality> findAllByOrderByPublishedAtDesc();
}
