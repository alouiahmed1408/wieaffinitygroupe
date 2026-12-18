package com.ClubWie.Actualities;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actualities")
public class ActualityController {
    @Autowired
    private ActualityService service;

    @GetMapping
    public List<Actuality> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Actuality one(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public Actuality create(@RequestBody Actuality a) { return service.create(a); }

    @PutMapping("/{id}")
    public Actuality update(@PathVariable Long id, @RequestBody Actuality a) { return service.update(id, a); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
