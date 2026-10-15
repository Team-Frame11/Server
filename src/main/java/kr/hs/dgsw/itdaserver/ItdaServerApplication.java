package kr.hs.dgsw.itdaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ItdaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ItdaServerApplication.class, args);
    }

}
