package com.ghaslab.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class VulnerableController {

    private final JdbcTemplate jdbc;

    public VulnerableController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Entrada de usuario concatenada en una consulta SQL
    @GetMapping("/users")
    public List<Map<String, Object>> users(@RequestParam String name) {
        return jdbc.queryForList("SELECT * FROM users WHERE name = '" + name + "'");
    }

    // Ruta de fichero construida con entrada de usuario
    @GetMapping("/files")
    public byte[] file(@RequestParam String path) throws IOException {
        return Files.readAllBytes(Path.of("/data/" + path));
    }

    // Comando del sistema con entrada de usuario
    @GetMapping("/ping")
    public String ping(@RequestParam String host) throws IOException {
        Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "ping -c 1 " + host});
        return new String(p.getInputStream().readAllBytes());
    }

    // Petición saliente a una URL que elige el usuario
    @GetMapping("/fetch")
    public String fetch(@RequestParam String url) throws IOException {
        try (InputStream in = URI.create(url).toURL().openStream()) {
            return new String(in.readAllBytes());
        }
    }
}