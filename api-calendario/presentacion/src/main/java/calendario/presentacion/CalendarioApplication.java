package calendario.presentacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Punto de entrada de la API Calendario.
 * Escanea todas las capas de la arquitectura Onion (paquete raiz "calendario").
 */
@SpringBootApplication(scanBasePackages = "calendario")
@EnableJpaRepositories(basePackages = "calendario.infraestructura.repositorios")
@EntityScan(basePackages = "calendario.infraestructura.entidades")
public class CalendarioApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalendarioApplication.class, args);
    }
}
