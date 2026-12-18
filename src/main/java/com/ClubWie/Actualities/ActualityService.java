package com.ClubWie.Actualities;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ActualityService {
    @Autowired
    private ActualityRepo repo;

    public List<Actuality> findAll() {
        return repo.findAllByOrderByPublishedAtDesc();
    }

    public Actuality findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Actuality not found"));
    }

    public Actuality create(Actuality input) {
        if (input.getTitle() == null || input.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (input.getPublishedAt() == null) {
            input.setPublishedAt(LocalDateTime.now());
        }
        return repo.save(new Actuality(input.getTitle().trim(), input.getContent(), input.getImage(), input.getPublishedAt(), input.getCategory()));
    }

    public Actuality update(Long id, Actuality input) {
        Actuality a = findById(id);
        if (input.getTitle() != null && !input.getTitle().isBlank()) a.setTitle(input.getTitle().trim());
        if (input.getContent() != null) a.setContent(input.getContent());
        if (input.getImage() != null) a.setImage(input.getImage());
        if (input.getPublishedAt() != null) a.setPublishedAt(input.getPublishedAt());
        if (input.getCategory() != null) a.setCategory(input.getCategory());
        return repo.save(a);
    }

    public void delete(Long id) {
        repo.delete(findById(id));
    }
}
