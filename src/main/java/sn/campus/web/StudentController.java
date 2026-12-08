package sn.campus.web;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import sn.campus.model.*;
import sn.campus.repo.*;
import sn.campus.service.SecurityConfig;

/** CRUD des étudiants. Lecture : admin = tous, étudiant = son dossier. Écriture : admin seulement. */
@RestController @RequestMapping("/api/students")
public class StudentController {
  private final StudentRepository repo; private final AppUserRepository users;
  public StudentController(StudentRepository r, AppUserRepository u) { repo = r; users = u; }

  @GetMapping
  public List<Student> list(Authentication a) {
    if (SecurityConfig.isAdmin(a)) return repo.findAll();
    Long id = users.findByUsername(a.getName()).map(u -> u.studentId).orElse(null);
    return id == null ? List.of() : repo.findAllById(List.of(id));
  }
  @PostMapping @PreAuthorize("hasRole('ADMIN')")
  public Student create(@RequestBody Student s) { s.id = null; s.paye = 0; return repo.save(s); }

  @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
  public Student update(@PathVariable Long id, @RequestBody Student in) {
    Student s = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    s.matricule = in.matricule; s.prenom = in.prenom; s.nom = in.nom; s.email = in.email;
    s.filiere = in.filiere; s.niveau = in.niveau; s.moyenne = in.moyenne; s.frais = in.frais;
    return repo.save(s);
  }
  @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
  public void delete(@PathVariable Long id) { repo.deleteById(id); }
}
