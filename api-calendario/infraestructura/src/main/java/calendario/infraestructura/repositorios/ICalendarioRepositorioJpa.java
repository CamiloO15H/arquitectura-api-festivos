package calendario.infraestructura.repositorios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import calendario.infraestructura.entidades.CalendarioEntidad;

public interface ICalendarioRepositorioJpa extends JpaRepository<CalendarioEntidad, Integer> {

    List<CalendarioEntidad> findByFechaBetweenOrderByFecha(LocalDate desde, LocalDate hasta);

    @Modifying
    @Query("DELETE FROM CalendarioEntidad c WHERE c.fecha BETWEEN :desde AND :hasta")
    int eliminarEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
