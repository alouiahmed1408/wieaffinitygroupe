package com.ClubWie.config;

import com.ClubWie.Admin.Admin;
import com.ClubWie.Admin.AdminRepo;
import com.ClubWie.Members.MemberRepo;
import com.ClubWie.Members.Membere;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/events", "/api/events/search/**", "/api/actualities", "/api/actualities/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/events/*/register", "/member", "/member/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/member/me", "/member/me/events").hasAnyRole("MEMBER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/member/me").hasAnyRole("MEMBER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/events/*/register").hasAnyRole("MEMBER", "ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/member", "/member/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/member/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/member/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/events").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/events/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/events/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/actualities").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/actualities/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/actualities/**").hasRole("ADMIN")
                        .anyRequest().hasRole("ADMIN"));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(AdminRepo adminRepo, MemberRepo memberRepo) {
        return username -> {
            String email = username.trim().toLowerCase();
            Admin admin = adminRepo.findByEmail(email);
            if (admin != null) {
                return User.withUsername(admin.getEmail())
                        .password(admin.getPassword())
                        .roles("ADMIN")
                        .build();
            }
            Membere member = memberRepo.findByEmail(email);
            if (member != null) {
                return User.withUsername(member.getEmail())
                        .password(member.getPassword())
                        .roles("MEMBER")
                        .build();
            }
            throw new UsernameNotFoundException(email);
        };
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origins}") List<String> origins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public CommandLineRunner seedAdmin(AdminRepo adminRepo,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${app.admin.email}") String email,
                                       @Value("${app.admin.password}") String password) {
        return args -> {
            if (adminRepo.count() == 0 && !email.isBlank() && !password.isBlank()) {
                adminRepo.save(new Admin("Admin", "Admin", email.trim().toLowerCase(), passwordEncoder.encode(password)));
            }
        };
    }
}
