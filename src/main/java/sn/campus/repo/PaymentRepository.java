package sn.campus.repo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.campus.model.Payment;
public interface PaymentRepository extends JpaRepository<Payment, Long> {
  List<Payment> findAllByOrderByDateDesc();
  List<Payment> findByStudentIdOrderByDateDesc(Long studentId);
}
