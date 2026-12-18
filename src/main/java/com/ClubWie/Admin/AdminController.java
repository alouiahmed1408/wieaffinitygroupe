package com.ClubWie.Admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;

    @GetMapping
    public List<Admin> findAll() {
        return adminService.findAll();
    }

    @PostMapping("/login")
    public Admin login(Authentication authentication) {
        return adminService.findByEmail(authentication.getName());
    }

    @PostMapping("/add")
    public Admin addAdmin(@RequestBody Admin newAdmin) {
        return adminService.addAdmin(newAdmin);
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteAdmin(Authentication authentication, @PathVariable String email) {
        adminService.deleteAdmin(authentication.getName(), email);
        return ResponseEntity.noContent().build();
    }
}
