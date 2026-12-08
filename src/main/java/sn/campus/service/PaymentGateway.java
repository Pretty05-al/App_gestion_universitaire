package sn.campus.service;
/** Contrat du service de paiement. Remplacez l'implémentation par Wave, Orange Money, PayDunya, Stripe… */
public interface PaymentGateway {
  record Result(boolean success, String reference) {}
  Result charge(long montant, String methode, String telephone);
}
