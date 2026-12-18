package com.ClubWie.Members;

import com.ClubWie.Events.Event;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member")
public class MemberController {
    @Autowired
    MemberService memberService;

    @GetMapping
    public List<Membere> search(@RequestParam(required = false) String role,
                                @RequestParam(required = false) String name) {
        return memberService.search(role, name);
    }

    @GetMapping("/me")
    public Membere me(Authentication authentication) {
        return memberService.findByEmail(authentication.getName());
    }

    @GetMapping("/me/events")
    public List<Event> myEvents(Authentication authentication) {
        return memberService.findEventsForMember(authentication.getName());
    }

    @PutMapping("/me")
    public Membere updateMe(Authentication authentication, @RequestBody Membere member) {
        return memberService.updateOwnProfile(authentication.getName(), member);
    }

    @GetMapping("/{email}")
    public Membere findByEmail(@PathVariable String email) {
        return memberService.findByEmail(email);
    }

    @PostMapping("/login")
    public ResponseEntity<Membere> login(@RequestBody Membere request) {
        Membere member = memberService.login(request.getEmail(), request.getPassword());
        if (member == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(member);
    }

    @PostMapping
    public Membere addMember(@RequestBody Membere member) {
        return memberService.addMember(member);
    }

    @PutMapping("/{email}")
    public Membere updateMember(@PathVariable String email, @RequestBody Membere member) {
        return memberService.updateMember(email, member);
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteMember(@PathVariable String email) {
        memberService.deleteMember(email);
        return ResponseEntity.noContent().build();
    }
}
