package sn.campus.service;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import sn.campus.model.Student;
import sn.campus.repo.StudentRepository;

/** Service IA : interroge l'API Anthropic avec le contexte lu dans la base étudiants. */
@Service
public class AiService {
  private final StudentRepository students;
  private final RestClient http = RestClient.create();
  @Value("${anthropic.api-key:}") private String key;
  @Value("${anthropic.model}") private String model;
  public AiService(StudentRepository students) { this.students = students; }

  @SuppressWarnings("unchecked")
  public String ask(String question, boolean admin, Long studentId) {
    List<Student> data = admin ? students.findAll()
        : studentId == null ? List.of() : students.findAllById(List.of(studentId));
    String ctx = data.stream().map(s -> s.prenom + " " + s.nom + " (" + s.filiere + " " + s.niveau
        + ", moyenne " + s.moyenne + "/20, solde dû " + s.getSolde() + " FCFA)").collect(Collectors.joining("; "));
    if (key == null || key.isBlank())
      return "Service IA non configuré : définissez la variable ANTHROPIC_API_KEY puis redémarrez. (" + data.size() + " dossier(s) disponible(s).)";
    String system = (admin ? "Tu es l'assistant de l'administration d'une université." : "Tu es un conseiller bienveillant pour un étudiant.")
        + " Réponds en français, de façon concise. Données : " + ctx;
    try {
      Map<String, Object> r = http.post().uri("https://api.anthropic.com/v1/messages")
          .header("x-api-key", key).header("anthropic-version", "2023-06-01").contentType(MediaType.APPLICATION_JSON)
          .body(Map.of("model", model, "max_tokens", 800, "system", system,
              "messages", List.of(Map.of("role", "user", "content", question))))
          .retrieve().body(Map.class);
      return (String) ((List<Map<String, Object>>) r.get("content")).get(0).get("text");
    } catch (Exception e) { return "L'assistant IA est indisponible : " + e.getMessage(); }
  }
}
