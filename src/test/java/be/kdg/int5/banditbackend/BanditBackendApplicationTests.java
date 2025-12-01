package be.kdg.int5.banditbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfig.class)
class BanditBackendApplicationTests {

    @Test
    void contextLoads() {
        System.out.println("contextLoads");
    }

}
