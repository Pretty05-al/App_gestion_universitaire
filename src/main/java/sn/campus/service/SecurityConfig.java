package sn.campus.service;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import sn.campus.repo.AppUserRepository;

/** Service d'authentification : HTTP Basic + mots de passe BCrypt + rôles ADMIN / STUDENT. */
@Configuration @EnableMethodSecurity
public class SecurityConfig {
  public static boolean isAdmin(Authentication a) {
    return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
  }
  @Bean SecurityFilterChain chain(HttpSecurity h) throws Exception {
    h.csrf(c -> c.disable())
     .authorizeHttpRequests(a -> a.requestMatchers("/api/**").authenticated().anyRequest().permitAll())
     // 401 sans en-tête WWW-Authenticate : pas de popup du navigateur, le frontend gère la connexion
     .httpBasic(b -> b.authenticationEntryPoint((req, res, ex) -> res.sendError(401)))
     .headers(x -> x.frameOptions(f -> f.sameOrigin()));
    return h.build();
  }
  @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }
  @Bean UserDetailsService userDetails(AppUserRepository users) {
    return name -> users.findByUsername(name)
      .map(u -> User.withUsername(u.username).password(u.password).roles(u.role).build())
      .orElseThrow(() -> new UsernameNotFoundException(name));
  }
}
