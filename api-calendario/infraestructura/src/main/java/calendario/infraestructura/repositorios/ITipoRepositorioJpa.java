package calendario.infraestructura.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import calendario.infraestructura.entidades.TipoEntidad;

public interface ITipoRepositorioJpa extends JpaRepository<TipoEntidad, Integer> {
}
