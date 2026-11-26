package calendario.core.integracion;

import java.util.List;

import calendario.dominio.dtos.FestivoDto;

/**
 * Contrato para obtener los festivos de un anio sin depender de HTTP ni de URLs.
 */
public interface IFestivoServicioExterno {

    List<FestivoDto> obtenerFestivos(int anio);
}
