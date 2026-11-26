package calendario.infraestructura.integracion;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import calendario.core.integracion.IFestivoServicioExterno;
import calendario.dominio.dtos.FestivoDto;

/**
 * Cliente de la API Festivos (Express + MongoDB).
 * La URL llega por variable de entorno (FESTIVOS_API_URL) para que funcione
 * igual en local y dentro de la red de Docker.
 */
@Service
public class FestivoServicioExterno implements IFestivoServicioExterno {

    private final RestTemplate restTemplate;

    @Value("${servicioexterno.festivos.url}")
    private String urlFestivos;

    public FestivoServicioExterno(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<FestivoDto> obtenerFestivos(int anio) {
        FestivoDto[] respuesta = restTemplate.getForObject(urlFestivos + "/" + anio, FestivoDto[].class);
        return respuesta == null ? List.of() : Arrays.asList(respuesta);
    }
}
