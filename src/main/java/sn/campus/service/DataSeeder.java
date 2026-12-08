package sn.campus.service;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import sn.campus.model.*;
import sn.campus.repo.*;

/** Données de démonstration au premier lancement. */
@Component
public class DataSeeder implements CommandLineRunner {
  private final StudentRepository students; private final AppUserRepository users;
  private final PaymentRepository payments; private final PasswordEncoder enc;
  public DataSeeder(StudentRepository s, AppUserRepository u, PaymentRepository p, PasswordEncoder e) { students = s; users = u; payments = p; enc = e; }

  private Student st(String mat, String pr, String nom, String f, String n, double moy, long frais, long paye) {
    Student s = new Student(); s.matricule = mat; s.prenom = pr; s.nom = nom; s.email = pr.toLowerCase() + "." + nom.toLowerCase() + "@exemple.sn";
    s.filiere = f; s.niveau = n; s.moyenne = moy; s.frais = frais; s.paye = paye; return students.save(s);
  }
  public void run(String... args) {
    if (students.count() > 0) return;
    Student awa = st("INF-2024-001", "Awa", "Diop", "Informatique", "L3", 15.4, 450000, 450000);
    st("GES-2024-014", "Moussa", "Ndiaye", "Gestion", "L2", 11.2, 400000, 200000);
    st("DRT-2023-007", "Fatou", "Sow", "Droit", "M1", 13.8, 500000, 250000);
    st("INF-2025-032", "Cheikh", "Fall", "Informatique", "L1", 8.6, 450000, 0);
    AppUser a = new AppUser(); a.username = "admin"; a.password = enc.encode("admin123"); a.role = "ADMIN"; users.save(a);
    AppUser e = new AppUser(); e.username = "etudiant"; e.password = enc.encode("etudiant123"); e.role = "STUDENT"; e.studentId = awa.id; users.save(e);
    Payment p = new Payment(); p.studentId = awa.id; p.montant = 450000; p.methode = "Wave"; p.ref = "TX-DEMO0001"; p.statut = "Payé"; payments.save(p);
  }
}
