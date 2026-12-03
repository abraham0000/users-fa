package com.example.firstapi;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @GetMapping
    public Map<String, String> getUsers() {
        return Map.of("message", "Solicitud para consultar todos los usuarios recibida");
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUser(@PathVariable Long id) {
        return Map.of(
                "message", "Solicitud para consultar el usuario recibida",
                "id", id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, Object> user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Solicitud para crear el usuario recibida",
                "user", user));
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, Object> user) {
        return Map.of(
                "message", "Solicitud para actualizar el usuario recibida",
                "id", id,
                "user", user);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteUser(@PathVariable Long id) {
        return Map.of(
                "message", "Solicitud para eliminar el usuario recibida",
                "id", id);
    }
}
