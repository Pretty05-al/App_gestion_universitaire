package sn.campus.model;
import jakarta.persistence.*;
@Entity
public class Student {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String matricule, prenom, nom, email, filiere, niveau;
  public double moyenne;
  public long frais;   // frais de scolarité (FCFA)
  public long paye;    // déjà payé (mis à jour par le service de paiement)
  public long getSolde() { return Math.max(0, frais - paye); }
}
