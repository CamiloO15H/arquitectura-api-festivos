package calendario.infraestructura.repositorios;

import java.util.List;

import org.springframework.stereotype.Repository;

import calendario.core.repositorios.ITipoRepositorio;
import calendario.dominio.entidades.Tipo;
import calendario.infraestructura.mapeadores.TipoMapeador;

@Repository
public class TipoRepositorio implements ITipoRepositorio {

    private final ITipoRepositorioJpa repositorioJpa;

    public TipoRepositorio(ITipoRepositorioJpa repositorioJpa) {
        this.repositorioJpa = repositorioJpa;
    }

    @Override
    public List<Tipo> listar() {
        return repositorioJpa.findAll().stream().map(TipoMapeador::aDominio).toList();
    }

    @Override
    public Tipo obtener(int id) {
        return repositorioJpa.findById(id).map(TipoMapeador::aDominio)
                .orElseThrow(() -> new IllegalStateException("No existe el tipo " + id + " en la base de datos"));
    }
}
