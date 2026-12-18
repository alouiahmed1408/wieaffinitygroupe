package com.ClubWie.Members;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MemberService {
    private static final String DEFAULT_ROLE = "MEMBER";

    @Autowired
    MemberRepo memberRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private boolean blank(String s) {
        return s == null || s.isBlank();
    }

    public List<Membere> findAll() {
        return memberRepo.findAll();
    }

    public List<Membere> search(String role, String name) {
        boolean hasRole = !blank(role);
        boolean hasName = !blank(name);
        List<Membere> result;
        if (hasName) {
            result = memberRepo.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(name.trim(), name.trim());
        } else if (hasRole) {
            result = memberRepo.findByRoleIgnoreCase(role.trim());
        } else {
            result = memberRepo.findAll();
        }
        if (hasName && hasRole) {
            result = result.stream().filter(m -> role.trim().equalsIgnoreCase(m.getRole())).toList();
        }
        return result;
    }

    public Membere findByEmail(String email) {
        Membere member = memberRepo.findByEmail(normalize(email));
        if (member == null) {
            throw new NoSuchElementException("Member not found");
        }
        return member;
    }

    public Membere login(String email, String rawPassword) {
        if (blank(email) || rawPassword == null) {
            return null;
        }
        Membere member = memberRepo.findByEmail(normalize(email));
        if (member != null && passwordEncoder.matches(rawPassword, member.getPassword())) {
            return member;
        }
        return null;
    }

    public Membere addMember(Membere input) {
        if (blank(input.getNom()) || blank(input.getPrenom()) || blank(input.getEmail())
                || input.getPassword() == null || input.getPassword().length() < 8) {
            throw new IllegalArgumentException("Name, first name, email and a password of at least 8 characters are required");
        }
        String email = normalize(input.getEmail());
        if (memberRepo.findByEmail(email) != null) {
            throw new IllegalStateException("A member with this email already exists");
        }
        Membere member = new Membere(input.getNom().trim(), input.getPrenom().trim(), input.getLinkedin(),
                email, passwordEncoder.encode(input.getPassword()), DEFAULT_ROLE);
        member.setPhoto(input.getPhoto());
        return memberRepo.save(member);
    }

    public Membere updateMember(String email, Membere input) {
        Membere m = findByEmail(email);

        if (!blank(input.getEmail())) {
            String newEmail = normalize(input.getEmail());
            if (!newEmail.equals(m.getEmail())) {
                if (memberRepo.findByEmail(newEmail) != null) {
                    throw new IllegalStateException("A member with this email already exists");
                }
                m.setEmail(newEmail);
            }
        }
        if (!blank(input.getPassword())) {
            if (input.getPassword().length() < 8) {
                throw new IllegalArgumentException("Password must be at least 8 characters");
            }
            m.setPassword(passwordEncoder.encode(input.getPassword()));
        }
        if (!blank(input.getRole())) {
            m.setRole(input.getRole().trim());
        }
        if (!blank(input.getNom())) {
            m.setNom(input.getNom().trim());
        }
        if (!blank(input.getPrenom())) {
            m.setPrenom(input.getPrenom().trim());
        }
        if (input.getLinkedin() != null) {
            m.setLinkedin(input.getLinkedin());
        }
        if (input.getPhoto() != null) {
            m.setPhoto(input.getPhoto());
        }
        return memberRepo.save(m);
    }

    @Transactional
    public void deleteMember(String email) {
        Membere m = findByEmail(email);
        for (var event : new ArrayList<>(m.getEvents())) {
            event.removeAttendee(m);
        }
        memberRepo.delete(m);
    }

    @Transactional(readOnly = true)
    public List<com.ClubWie.Events.Event> findEventsForMember(String email) {
        Membere m = findByEmail(email);
        return new ArrayList<>(m.getEvents());
    }

    public Membere updateOwnProfile(String email, Membere input) {
        Membere m = findByEmail(email);
        if (!blank(input.getEmail())) {
            String newEmail = normalize(input.getEmail());
            if (!newEmail.equals(m.getEmail())) {
                if (memberRepo.findByEmail(newEmail) != null) {
                    throw new IllegalStateException("A member with this email already exists");
                }
                m.setEmail(newEmail);
            }
        }
        if (!blank(input.getPassword())) {
            if (input.getPassword().length() < 8) {
                throw new IllegalArgumentException("Password must be at least 8 characters");
            }
            m.setPassword(passwordEncoder.encode(input.getPassword()));
        }
        if (!blank(input.getNom())) {
            m.setNom(input.getNom().trim());
        }
        if (!blank(input.getPrenom())) {
            m.setPrenom(input.getPrenom().trim());
        }
        if (input.getLinkedin() != null) {
            m.setLinkedin(input.getLinkedin());
        }
        // role is intentionally NOT updated here: only admins can change roles.
        return memberRepo.save(m);
    }
}
