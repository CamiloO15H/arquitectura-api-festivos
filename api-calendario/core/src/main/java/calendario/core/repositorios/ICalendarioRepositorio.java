package calendario.core.repositorios;

import java.util.List;

import calendario.dominio.entidades.Calendario;

public interface ICalendarioRepositorio {

    List<Calendario> listarPorAnio(int anio);

    void eliminarPorAnio(int anio);

    void guardarTodos(List<Calendario> dias);
}
