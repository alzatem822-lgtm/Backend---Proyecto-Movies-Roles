package com.backend.movies.users.controllers;

import com.backend.movies.users.models.Admin;
import com.backend.movies.users.repositories.AdminRepository;
import com.backend.movies.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admins")
@CrossOrigin
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Crear un nuevo admin
    @PostMapping
    public ResponseEntity<Admin> createAdmin(@RequestBody Admin admin) {
        // Encriptar contraseña
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        Admin savedAdmin = adminRepository.save(admin);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAdmin);
    }

    // Login admin
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Admin loginAdmin) {
        Optional<Admin> adminOpt = adminRepository.findByEmail(loginAdmin.getEmail());

        if(adminOpt.isPresent() &&
           passwordEncoder.matches(loginAdmin.getPassword(), adminOpt.get().getPassword())) {
            
            String token = JwtUtil.generateToken(adminOpt.get().getEmail());
            return ResponseEntity.ok(Map.of("token", token));

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    // Obtener todos los admins
    @GetMapping
    public ResponseEntity<?> getAllAdmins() {
        return ResponseEntity.ok(adminRepository.findAll());
    }
}
