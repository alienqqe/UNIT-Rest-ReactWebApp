package sk.upjs.ics.restServer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "sk.upjs.ics")
public class UNITRestServer {
    public static void main(String[] args) {
        SpringApplication.run(UNITRestServer.class, args);
    }
}
