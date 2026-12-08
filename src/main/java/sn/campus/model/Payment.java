package sn.campus.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class Payment {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long studentId; public long montant; public String methode, ref, statut;
  public Instant date = Instant.now();
}
