package homework.filechange.runner;

import homework.filechange.repository.S3Repository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class S3InitializerRunner implements ApplicationRunner {

    private final S3Repository repository;

    public S3InitializerRunner(S3Repository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (repository.existsBucket()) {
            log.info("Bucket already exists");
            return;
        }

        log.info("Bucket not found. Creating...");
        repository.createBucket();
        log.info("Bucket created");
    }
}
