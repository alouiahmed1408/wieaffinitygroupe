package com.ClubWie.Events;

import com.ClubWie.Members.Membere;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    @Autowired
    private EventService eventService;

    @GetMapping
    public List<Event> getAllEvents() {
        return eventService.findAll();
    }

    @GetMapping("/search/title")
    public List<Event> getEventsByTitle(@RequestParam String title) {
        return eventService.findByTitle(title);
    }

    @GetMapping("/search/date")
    public List<Event> getEventsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return eventService.findByDate(date);
    }

    @GetMapping("/{id}/attendees")
    public List<Membere> getAttendees(@PathVariable Long id) {
        return eventService.getAttendees(id);
    }

    @PostMapping
    public Event createEvent(@RequestBody Event event) {
        return eventService.createEvent(event);
    }

    @PutMapping("/{id}")
    public Event updateEvent(@PathVariable Long id, @RequestBody Event event) {
        return eventService.updateEvent(id, event);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{eventId}/register")
    public ResponseEntity<Void> registerMember(@PathVariable Long eventId, @RequestParam String email) {
        eventService.registerMemberToEvent(eventId, email);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{eventId}/register")
    public ResponseEntity<Void> unregisterMember(@PathVariable Long eventId, @RequestParam String email, Authentication authentication) {
        // Admins may unregister anyone; members may only unregister themselves.
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MEMBER"))) {
            String self = authentication.getName();
            if (self == null || !self.equalsIgnoreCase(email.trim())) {
                return ResponseEntity.status(403).build();
            }
        }
        eventService.unregisterMemberFromEvent(eventId, email);
        return ResponseEntity.noContent().build();
    }
}
