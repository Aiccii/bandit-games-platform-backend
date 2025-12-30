package be.kdg.int5.banditbackend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.modulith.Modulith;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Modulith
@EnableAsync
@EnableScheduling
public class BanditBackendApplication {

    private static final Logger log = LoggerFactory.getLogger(BanditBackendApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(BanditBackendApplication.class, args);
    }

    @EventListener(ApplicationStartedEvent.class)
    void onApplicationStarted() {
        ApplicationModules modules = ApplicationModules.of(BanditBackendApplication.class);
        modules.forEach(module -> log.info("\n{}", module));
    }
}
