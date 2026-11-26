package calendario.infraestructura.mapeadores;

import calendario.dominio.entidades.Calendario;
import calendario.infraestructura.entidades.CalendarioEntidad;

/**
 * Convierte entre el objeto de dominio Calendario y la entidad JPA CalendarioEntidad.
 */
public class CalendarioMapeador {

    private CalendarioMapeador() {
    }

    public static Calendario aDominio(CalendarioEntidad entidad) {
        return new Calendario(entidad.getId(), entidad.getFecha(),
                TipoMapeador.aDominio(entidad.getTipo()), entidad.getDescripcion());
    }

    public static CalendarioEntidad aEntidad(Calendario calendario) {
        CalendarioEntidad entidad = new CalendarioEntidad();
        entidad.setId(calendario.getId());
        entidad.setFecha(calendario.getFecha());
        entidad.setTipo(TipoMapeador.aEntidad(calendario.getTipo()));
        entidad.setDescripcion(calendario.getDescripcion());
        return entidad;
    }
}
