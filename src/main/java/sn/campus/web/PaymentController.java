package sn.campus.web;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import sn.campus.model.*;
import sn.campus.repo.*;
import sn.campus.service.*;

/** Orchestration : contrôle d'accès (auth) -> passerelle de paiement -> mise à jour du solde étudiant. */
@RestController @RequestMapping("/api/payments")
public class PaymentController {
  public record Checkout(Long studentId, long montant, String methode, String telephone) {}
  private final PaymentRepository payments; private final StudentRepository students;
  private final AppUserRepository users; private final PaymentGateway gateway;
  public PaymentController(PaymentRepository p, StudentRepository s, AppUserRepository u, PaymentGateway g) { payments = p; students = s; users = u; gateway = g; }

  @GetMapping
  public List<Payment> list(Authentication a) {
    if (SecurityConfig.isAdmin(a)) return payments.findAllByOrderByDateDesc();
    Long id = users.findByUsername(a.getName()).map(u -> u.studentId).orElse(-1L);
    return payments.findByStudentIdOrderByDateDesc(id);
  }
  @PostMapping("/checkout") @Transactional
  public Payment checkout(@RequestBody Checkout c, Authentication a) {
    Student s = students.findById(c.studentId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (!SecurityConfig.isAdmin(a)) {
      Long mine = users.findByUsername(a.getName()).map(u -> u.studentId).orElse(null);
      if (!s.id.equals(mine)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    if (c.montant() <= 0 || c.montant() > s.getSolde()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Montant invalide");
    PaymentGateway.Result r = gateway.charge(c.montant(), c.methode(), c.telephone());
    Payment p = new Payment();
    p.studentId = s.id; p.montant = c.montant(); p.methode = c.methode(); p.ref = r.reference();
    p.statut = r.success() ? "Payé" : "Échoué";
    if (r.success()) { s.paye += c.montant(); students.save(s); }
    return payments.save(p);
  }
}
