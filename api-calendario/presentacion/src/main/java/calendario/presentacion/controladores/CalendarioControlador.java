package calendario.presentacion.controladores;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import calendario.core.servicios.ICalendarioServicio;
import calendario.dominio.entidades.Calendario;

@RestController
@RequestMapping("/api/calendario")
public class CalendarioControlador {

    private final ICalendarioServicio servicio;

    public CalendarioControlador(ICalendarioServicio servicio) {
        this.servicio = servicio;
    }

    /** Genera y guarda el calendario del anio. Retorna true si el proceso fue exitoso. */
    @GetMapping("/generar/{anio}")
    public boolean generar(@PathVariable int anio) {
        return servicio.generar(anio);
    }

    /** Retorna el calendario completo del anio con los dias clasificados. */
    @GetMapping("/listar/{anio}")
    public List<Calendario> listar(@PathVariable int anio) {
        return servicio.listar(anio);
    }
}
