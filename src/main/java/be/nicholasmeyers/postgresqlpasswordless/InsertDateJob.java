package be.nicholasmeyers.postgresqlpasswordless;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InsertDateJob {

    private static final Logger log = LoggerFactory.getLogger(InsertDateJob.class);

    private final InfoJpaRepository infoJpaRepository;

    public InsertDateJob(InfoJpaRepository infoJpaRepository) {
        this.infoJpaRepository = infoJpaRepository;
    }

    @Scheduled(initialDelay = 5_000, fixedRate = 1_000)
    public void run() {
        log.info("⬇️ Insert date");
        InfoJpaEntity infoJpaEntity = new InfoJpaEntity();
        infoJpaRepository.saveAndFlush(infoJpaEntity);
    }
}
