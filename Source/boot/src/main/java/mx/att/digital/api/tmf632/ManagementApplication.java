package mx.att.digital.api.tmf632;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

/**
 * The Class ManagementApplication.
 */
@SpringBootApplication
@EntityScan("mx.att.digital.api.tmf632.models")
@ComponentScan(basePackages = { 
    "mx.att.digital.api.tmf632",
    "mx.att.digital.api.tmf632.connectors",
    "mx.att.digital.api.tmf632.routing",
    "mx.att.digital.api.tmf632.adapters",
    "mx.att.digital.api.tmf632.services",
    "mx.att.digital.api.tmf632.ports"
})
public class ManagementApplication {

    /**
     * The main method.
     *
     * @param args the arguments
     */
    public static void main(String[] args) {
		SpringApplication.run(ManagementApplication.class, args);
	}
}