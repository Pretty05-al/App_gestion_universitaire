package sn.campus.web;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import sn.campus.repo.AppUserRepository;
import sn.campus.service.*;

@RestController @RequestMapping("/api/ai")
public class AiController {
  private final AiService ai; private final AppUserRepository users;
  public AiController(AiService ai, AppUserRepository users) { this.ai = ai; this.users = users; }
  @PostMapping("/ask")
  public Map<String, String> ask(@RequestBody Map<String, String> body, Authentication a) {
    Long sid = users.findByUsername(a.getName()).map(u -> u.studentId).orElse(null);
    return Map.of("answer", ai.ask(body.getOrDefault("question", ""), SecurityConfig.isAdmin(a), sid));
  }
}
