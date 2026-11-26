package calendario.infraestructura.mapeadores;

import calendario.dominio.entidades.Tipo;
import calendario.infraestructura.entidades.TipoEntidad;

/**
 * Convierte entre el objeto de dominio Tipo y la entidad JPA TipoEntidad.
 */
public class TipoMapeador {

    private TipoMapeador() {
    }

    public static Tipo aDominio(TipoEntidad entidad) {
        if (entidad == null) {
            return null;
        }
        return new Tipo(entidad.getId(), entidad.getTipo());
    }

    public static TipoEntidad aEntidad(Tipo tipo) {
        if (tipo == null) {
            return null;
        }
        TipoEntidad entidad = new TipoEntidad();
        entidad.setId(tipo.getId());
        entidad.setTipo(tipo.getTipo());
        return entidad;
    }
}
