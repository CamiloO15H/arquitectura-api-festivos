package calendario.presentacion.controladores;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import calendario.core.servicios.ITipoServicio;
import calendario.dominio.entidades.Tipo;

@RestController
@RequestMapping("/api/tipos")
public class TipoControlador {

    private final ITipoServicio servicio;

    public TipoControlador(ITipoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/listar")
    public List<Tipo> listar() {
        return servicio.listar();
    }
}
