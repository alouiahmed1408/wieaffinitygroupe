package com.ClubWie.Events;

import com.ClubWie.Members.Membere;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "bytea")
    private byte[] posterImage;
    private LocalDateTime date;

    private LocalDateTime registrationDeadline;
    private String location;
    private String format;
    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "event_registrations",
            joinColumns = @JoinColumn(name = "event_id"),
            inverseJoinColumns = @JoinColumn(name = "member_id")
    )
    private Set<Membere> attendees = new HashSet<>();


    public Event() {
    }

    public Event(String title, String description, byte[] posterImage, LocalDateTime date, LocalDateTime registrationDeadline, String location, String format) {
        this.title = title;
        this.description = description;
        this.posterImage = posterImage;
        this.date = date;
        this.registrationDeadline = registrationDeadline;
        this.location = location;
        this.format = format;
    }

    public Long getId() {
        return id;
    }



    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getPosterImage() {
        return posterImage;
    }

    public void setPosterImage(byte[] posterImage) {
        this.posterImage = posterImage;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
    public Set<Membere> getAttendees() {
        return attendees;
    }

    public void setAttendees(Set<Membere> attendees) {
        this.attendees = attendees;
    }

    public int getAttendeeCount() {
        return attendees.size();
    }

    public void addAttendee(Membere member) {
        attendees.add(member);
        member.getEvents().add(this);
    }

    public void removeAttendee(Membere member) {
        attendees.remove(member);
        member.getEvents().remove(this);
    }
}
