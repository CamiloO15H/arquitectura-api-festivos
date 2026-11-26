package calendario.core.servicios;

import java.util.List;

import calendario.dominio.entidades.Calendario;

public interface ICalendarioServicio {

    /** Genera y guarda los dias del anio clasificados. Retorna true si el proceso termino bien. */
    boolean generar(int anio);

    /** Retorna el calendario completo del anio con los dias clasificados. */
    List<Calendario> listar(int anio);
}
