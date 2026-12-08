package sn.campus.repo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.campus.model.AppUser;
public interface AppUserRepository extends JpaRepository<AppUser, Long> { Optional<AppUser> findByUsername(String username); }
