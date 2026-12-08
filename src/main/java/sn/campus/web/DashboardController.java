package sn.campus.web;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import sn.campus.model.*;
import sn.campus.repo.*;

@RestController @RequestMapping("/api")
public class DashboardController {
  private final AppUserRepository users; private final StudentRepository students; private final PaymentRepository payments;
  public DashboardController(AppUserRepository u, StudentRepository s, PaymentRepository p) { users = u; students = s; payments = p; }

  @GetMapping("/me")
  public Map<String, Object> me(Authentication a) {
    AppUser u = users.findByUsername(a.getName()).orElseThrow();
    Map<String, Object> m = new HashMap<>();
    m.put("username", u.username); m.put("role", u.role); m.put("studentId", u.studentId);
    return m;
  }
  @GetMapping("/stats") @PreAuthorize("hasRole('ADMIN')")
  public Map<String, Object> stats() {
    List<Student> all = students.findAll();
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("students", all.size());
    m.put("average", all.stream().mapToDouble(s -> s.moyenne).average().orElse(0));
    m.put("collected", all.stream().mapToLong(s -> s.paye).sum());
    m.put("unpaid", all.stream().mapToLong(Student::getSolde).sum());
    m.put("payments", payments.count());
    m.put("byFiliere", all.stream().collect(Collectors.groupingBy(s -> s.filiere, TreeMap::new, Collectors.counting())));
    return m;
  }
}
