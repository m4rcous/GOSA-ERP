package gosa.erp.auth.repository;

import gosa.erp.auth.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    @Query("""
            SELECT COUNT(a) FROM LoginAttempt a
            WHERE a.username = :username
              AND a.exitoso = false
              AND a.fechaHora >= :desde
            """)
    long contarIntentosFallidosDesde(
            @Param("username") String username,
            @Param("desde") LocalDateTime desde
    );
}
