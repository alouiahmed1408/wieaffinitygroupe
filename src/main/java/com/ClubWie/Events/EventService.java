package com.ClubWie.Events;

import com.ClubWie.Members.MemberRepo;
import com.ClubWie.Members.Membere;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EventService {
    @Autowired
    private EventRepo eventRepo;
    @Autowired
    private MemberRepo memberRepo;

    public List<Event> findByTitle(String title) {
        return eventRepo.findByTitleContainingIgnoreCaseOrderByDateAsc(title.trim());
    }

    public List<Event> findByDate(LocalDate date) {
        return eventRepo.findByDateGreaterThanEqualAndDateLessThanOrderByDateAsc(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    public List<Event> findAll() {
        return eventRepo.findAll(Sort.by("date"));
    }

    private Event getEvent(Long id) {
        return eventRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Event not found"));
    }

    private void validate(Event event) {
        if (event.getTitle() == null || event.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (event.getDate() == null) {
            throw new IllegalArgumentException("Date is required");
        }
        if (event.getRegistrationDeadline() == null) {
            event.setRegistrationDeadline(event.getDate());
        }
        if (event.getRegistrationDeadline().isAfter(event.getDate())) {
            throw new IllegalArgumentException("Registration deadline must not be after the event date");
        }
    }

    public Event createEvent(Event input) {
        Event event = new Event(input.getTitle(), input.getDescription(), input.getPosterImage(),
                input.getDate(), input.getRegistrationDeadline(), input.getLocation(), input.getFormat());
        validate(event);
        return eventRepo.save(event);
    }

    public Event updateEvent(Long id, Event input) {
        Event event = getEvent(id);
        if (input.getTitle() != null) {
            event.setTitle(input.getTitle());
        }
        if (input.getDescription() != null) {
            event.setDescription(input.getDescription());
        }
        if (input.getPosterImage() != null) {
            event.setPosterImage(input.getPosterImage());
        }
        if (input.getDate() != null) {
            event.setDate(input.getDate());
        }
        if (input.getRegistrationDeadline() != null) {
            event.setRegistrationDeadline(input.getRegistrationDeadline());
        }
        if (input.getLocation() != null) {
            event.setLocation(input.getLocation());
        }
        if (input.getFormat() != null) {
            event.setFormat(input.getFormat());
        }
        validate(event);
        return eventRepo.save(event);
    }

    public void deleteEvent(Long id) {
        eventRepo.delete(getEvent(id));
    }

    @Transactional(readOnly = true)
    public List<Membere> getAttendees(Long eventId) {
        return new ArrayList<>(getEvent(eventId).getAttendees());
    }

    private Membere getMember(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        Membere member = memberRepo.findByEmail(email.trim().toLowerCase());
        if (member == null) {
            throw new NoSuchElementException("Member not found");
        }
        return member;
    }

    @Transactional
    public void registerMemberToEvent(Long eventId, String email) {
        Event event = getEvent(eventId);
        Membere member = getMember(email);
        LocalDateTime now = LocalDateTime.now();

        if (event.getRegistrationDeadline() != null && now.isAfter(event.getRegistrationDeadline())) {
            throw new IllegalStateException("Registration is closed for this event");
        }
        if (event.getDate() != null && now.isAfter(event.getDate())) {
            throw new IllegalStateException("This event has already taken place");
        }
        boolean already = event.getAttendees().stream().anyMatch(a -> a.getId().equals(member.getId()));
        if (already) {
            throw new IllegalStateException("Member is already registered to this event");
        }
        event.addAttendee(member);
        eventRepo.save(event);
    }

    @Transactional
    public void unregisterMemberFromEvent(Long eventId, String email) {
        Event event = getEvent(eventId);
        Membere member = getMember(email);
        Membere registered = event.getAttendees().stream()
                .filter(a -> a.getId().equals(member.getId()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Member is not registered to this event"));
        event.removeAttendee(registered);
        eventRepo.save(event);
    }
}
