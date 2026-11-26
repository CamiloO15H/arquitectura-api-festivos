package calendario.aplicacion.servicios;

import java.util.List;

import org.springframework.stereotype.Service;

import calendario.core.repositorios.ITipoRepositorio;
import calendario.core.servicios.ITipoServicio;
import calendario.dominio.entidades.Tipo;

@Service
public class TipoServicio implements ITipoServicio {

    private final ITipoRepositorio tipoRepositorio;

    public TipoServicio(ITipoRepositorio tipoRepositorio) {
        this.tipoRepositorio = tipoRepositorio;
    }

    @Override
    public List<Tipo> listar() {
        return tipoRepositorio.listar();
    }
}
