package cl.duoc.mastermartini.servidor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Arranco el microservicio de recetas de Master Martini.
@SpringBootApplication
public class MastermartiniServidorApplication {

	public static void main(String[] args) {
		SpringApplication.run(MastermartiniServidorApplication.class, args);
	}

}
