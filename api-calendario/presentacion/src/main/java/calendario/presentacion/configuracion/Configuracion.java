package calendario.presentacion.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class Configuracion {

    /** Cliente HTTP usado para integrarse con la API Festivos. */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("API Calendario laboral")
                .version("1.0.0")
                .description("Spring Boot + PostgreSQL, arquitectura Onion. Cliente de la API Festivos (Express + MongoDB)."));
    }
}
