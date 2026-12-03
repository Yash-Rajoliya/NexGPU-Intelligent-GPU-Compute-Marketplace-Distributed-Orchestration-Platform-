import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WorkloadServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            WorkloadServiceApplication.class,
            args);
    }
}