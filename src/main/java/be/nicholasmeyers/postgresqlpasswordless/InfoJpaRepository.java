package be.nicholasmeyers.postgresqlpasswordless;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface InfoJpaRepository extends JpaRepository<InfoJpaEntity, UUID> {
}
