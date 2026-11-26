package calendario.infraestructura.repositorios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import calendario.core.repositorios.ICalendarioRepositorio;
import calendario.dominio.entidades.Calendario;
import calendario.infraestructura.entidades.CalendarioEntidad;
import calendario.infraestructura.mapeadores.CalendarioMapeador;

@Repository
public class CalendarioRepositorio implements ICalendarioRepositorio {

    private final ICalendarioRepositorioJpa repositorioJpa;
    private final ITipoRepositorioJpa tipoRepositorioJpa;

    public CalendarioRepositorio(ICalendarioRepositorioJpa repositorioJpa, ITipoRepositorioJpa tipoRepositorioJpa) {
        this.repositorioJpa = repositorioJpa;
        this.tipoRepositorioJpa = tipoRepositorioJpa;
    }

    @Override
    public List<Calendario> listarPorAnio(int anio) {
        return repositorioJpa
                .findByFechaBetweenOrderByFecha(LocalDate.of(anio, 1, 1), LocalDate.of(anio, 12, 31))
                .stream().map(CalendarioMapeador::aDominio).toList();
    }

    @Override
    @Transactional
    public void eliminarPorAnio(int anio) {
        repositorioJpa.eliminarEntre(LocalDate.of(anio, 1, 1), LocalDate.of(anio, 12, 31));
    }

    @Override
    @Transactional
    public void guardarTodos(List<Calendario> dias) {
        List<CalendarioEntidad> entidades = dias.stream().map(dia -> {
            CalendarioEntidad entidad = CalendarioMapeador.aEntidad(dia);
            // Referencia administrada por JPA al tipo que ya existe en la tabla tipo
            entidad.setTipo(tipoRepositorioJpa.getReferenceById(dia.getTipo().getId()));
            return entidad;
        }).toList();
        repositorioJpa.saveAll(entidades);
    }
}
