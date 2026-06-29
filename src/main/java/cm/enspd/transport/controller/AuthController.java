package cm.enspd.transport.controller;

import cm.enspd.transport.config.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    body.get("username"),
                    body.get("password")
                )
            );

            String token = jwtUtils.generateToken(auth.getName());

            return ResponseEntity.ok(Map.of(
                "token",    token,
                "username", auth.getName(),
                "message",  "Connexion réussie"
            ));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401)
                .body(Map.of("message", "Identifiants incorrects"));
        }
    }
}
