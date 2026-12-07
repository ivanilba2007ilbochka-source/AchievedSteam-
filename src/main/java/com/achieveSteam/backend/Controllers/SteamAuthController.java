package com.achieveSteam.backend.Controllers;

import com.achieveSteam.backend.Services.SteamAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/auth/steam")
public class SteamAuthController {


    private final SteamAuthService steamAuthService;

    public SteamAuthController(SteamAuthService steamAuthService) {
        this.steamAuthService = steamAuthService;
    }

    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        return ResponseEntity.status(302)
                .location(URI.create(steamAuthService.buildLoginUrl()))
                .build();
    }

    @GetMapping("/session")
    public ResponseEntity<Void> session(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("steamId") == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> delete (HttpServletRequest request){
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("steamId") == null){
            return ResponseEntity.status(401).build();
        }

        String steamId = (String) session.getAttribute("steamId");
        steamAuthService.deleteUser(steamId);
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(HttpServletRequest request, HttpSession session) {
        Optional<String> steamId = steamAuthService.verifyAndGetSteamId(request);

        if (steamId.isEmpty()) {
            return ResponseEntity.status(302)
                    .location(URI.create("/?error=steam"))
                    .build();
        }

        session.setAttribute("steamId", steamId.get());

        return ResponseEntity.status(302)
                .location(URI.create("/"))
                .build();
    }
}
