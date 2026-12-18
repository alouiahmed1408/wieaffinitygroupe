package com.ClubWie.Members;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberRepo extends JpaRepository<Membere, Long> {
    Membere findByEmail(String email);

    List<Membere> findByRoleIgnoreCase(String role);

    List<Membere> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
}
