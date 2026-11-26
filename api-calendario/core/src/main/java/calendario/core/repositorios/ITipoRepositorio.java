package calendario.core.repositorios;

import java.util.List;

import calendario.dominio.entidades.Tipo;

public interface ITipoRepositorio {

    List<Tipo> listar();

    Tipo obtener(int id);
}
