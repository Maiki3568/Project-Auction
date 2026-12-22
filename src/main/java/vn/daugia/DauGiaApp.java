package vn.daugia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DauGiaApp {
    public static void main(String[] args) {
        SpringApplication.run(DauGiaApp.class, args);
    }
}
