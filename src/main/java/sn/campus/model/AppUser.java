package sn.campus.model;
import jakarta.persistence.*;
@Entity @Table(name = "app_user")
public class AppUser {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @Column(unique = true) public String username;
  public String password;   // hash BCrypt
  public String role;       // ADMIN ou STUDENT
  public Long studentId;    // dossier lié (rôle STUDENT)
}
