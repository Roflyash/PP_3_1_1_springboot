package web.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import web.model.User;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findAllByDeletedFalse();
    boolean existsByEmailAndDeletedFalse(String email);
    boolean existsByEmailAndIdNotAndDeletedFalse(String email, Long id);
}