package be.nicholasmeyers.postgresqlpasswordless;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Table(name = "info")
@Entity
@EntityListeners(AuditingEntityListener.class)
public class InfoJpaEntity {

    @Id
    @Column(name = "id", nullable = false, unique = true, updatable = false)
    private UUID id;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    public InfoJpaEntity() {
        this.id = UUID.randomUUID();
        this.date = LocalDateTime.now();
    }
}

