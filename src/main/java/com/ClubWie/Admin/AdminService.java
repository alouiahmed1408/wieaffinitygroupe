package com.ClubWie.Admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AdminService {
    @Autowired
    private AdminRepo adminRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Admin> findAll() {
        return adminRepo.findAll();
    }

    public Admin findByEmail(String email) {
        Admin admin = adminRepo.findByEmail(email.trim().toLowerCase());
        if (admin == null) {
            throw new NoSuchElementException("Admin not found");
        }
        return admin;
    }

    public Admin addAdmin(Admin input) {
        if (input.getEmail() == null || input.getEmail().isBlank()
                || input.getPassword() == null || input.getPassword().length() < 8) {
            throw new IllegalArgumentException("Email and a password of at least 8 characters are required");
        }
        String email = input.getEmail().trim().toLowerCase();
        if (adminRepo.findByEmail(email) != null) {
            throw new IllegalStateException("Admin already exists");
        }
        Admin admin = new Admin(input.getNom(), input.getPrenom(), email, passwordEncoder.encode(input.getPassword()));
        return adminRepo.save(admin);
    }

    public void deleteAdmin(String requesterEmail, String targetEmail) {
        String target = targetEmail.trim().toLowerCase();
        if (target.equals(requesterEmail.trim().toLowerCase())) {
            throw new IllegalStateException("You cannot delete your own account");
        }
        Admin admin = adminRepo.findByEmail(target);
        if (admin == null) {
            throw new NoSuchElementException("Admin not found");
        }
        adminRepo.delete(admin);
    }
}
