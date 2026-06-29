package cm.enspd.transport.config;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;

    // @Lazy sur PasswordEncoder pour casser le cycle
    public CustomUserDetailsService(@Lazy PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Utilisateurs en mémoire — mot de passe : admin123
        return switch (username) {
            case "admin" -> User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .roles("ADMIN")
                    .build();
            case "gestionnaire" -> User.builder()
                    .username("gestionnaire")
                    .password(passwordEncoder.encode("admin123"))
                    .roles("GESTIONNAIRE")
                    .build();
            default -> throw new UsernameNotFoundException(
                    "Utilisateur introuvable : " + username);
        };
    }
}
