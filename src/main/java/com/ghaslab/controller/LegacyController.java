package com.ghaslab.controller;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Random;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.springframework.web.bind.annotation.*;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

@RestController
@RequestMapping("/api/legacy")
public class LegacyController {

    // XML de usuario parseado con la configuración por defecto
    @PostMapping(value = "/import", consumes = "application/xml")
    public String importXml(@RequestBody String xml) throws Exception {
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = db.parse(new InputSource(new StringReader(xml)));
        return doc.getDocumentElement().getTextContent();
    }

    // Objeto Java deserializado desde el cuerpo de la petición
    @PostMapping("/session")
    public String restore(@RequestBody byte[] data) throws Exception {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data))) {
            return String.valueOf(in.readObject());
        }
    }

    // Token de sesión con hash débil y aleatorio predecible
    @GetMapping("/token")
    public String token(@RequestParam String user) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest((user + new Random().nextInt()).getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}