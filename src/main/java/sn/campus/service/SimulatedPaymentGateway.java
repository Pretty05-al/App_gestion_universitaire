package sn.campus.service;
import java.util.UUID;
import org.springframework.stereotype.Service;
/** Mode démonstration : aucune somme réelle n'est prélevée. */
@Service
public class SimulatedPaymentGateway implements PaymentGateway {
  public Result charge(long montant, String methode, String telephone) {
    return new Result(true, "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
  }
}
