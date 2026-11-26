package calendario.aplicacion.servicios;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import calendario.core.integracion.IFestivoServicioExterno;
import calendario.core.repositorios.ICalendarioRepositorio;
import calendario.core.repositorios.ITipoRepositorio;
import calendario.core.servicios.ICalendarioServicio;
import calendario.dominio.dtos.FestivoDto;
import calendario.dominio.entidades.Calendario;
import calendario.dominio.entidades.Tipo;

/**
 * Logica de negocio del calendario laboral.
 * Pide UNA sola vez la lista de festivos del anio a la API Festivos, la deja en memoria
 * y con ella clasifica cada dia del anio (laboral, fin de semana o festivo).
 */
@Service
public class CalendarioServicio implements ICalendarioServicio {

    public static final int TIPO_LABORAL = 1;
    public static final int TIPO_FIN_SEMANA = 2;
    public static final int TIPO_FESTIVO = 3;

    private static final String[] NOMBRES_DIAS = {
            "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" };

    private final ICalendarioRepositorio calendarioRepositorio;
    private final ITipoRepositorio tipoRepositorio;
    private final IFestivoServicioExterno festivoServicioExterno;

    public CalendarioServicio(ICalendarioRepositorio calendarioRepositorio,
            ITipoRepositorio tipoRepositorio,
            IFestivoServicioExterno festivoServicioExterno) {
        this.calendarioRepositorio = calendarioRepositorio;
        this.tipoRepositorio = tipoRepositorio;
        this.festivoServicioExterno = festivoServicioExterno;
    }

    @Override
    public boolean generar(int anio) {
        try {
            List<Calendario> dias = clasificarDias(anio, festivoServicioExterno.obtenerFestivos(anio));
            // Si el anio ya existia se reemplaza, para poder volver a generarlo
            calendarioRepositorio.eliminarPorAnio(anio);
            calendarioRepositorio.guardarTodos(dias);
            return true;
        } catch (Exception e) {
            System.err.println("No fue posible generar el calendario " + anio + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Calendario> listar(int anio) {
        return calendarioRepositorio.listarPorAnio(anio);
    }

    /**
     * Recorre todos los dias del anio y los clasifica.
     */
    public List<Calendario> clasificarDias(int anio, List<FestivoDto> festivos) {
        Map<LocalDate, String> mapaFestivos = new HashMap<>();
        for (FestivoDto festivo : festivos) {
            mapaFestivos.put(LocalDate.parse(festivo.getFecha()), festivo.getFestivo());
        }

        Tipo laboral = tipoRepositorio.obtener(TIPO_LABORAL);
        Tipo finSemana = tipoRepositorio.obtener(TIPO_FIN_SEMANA);
        Tipo festivo = tipoRepositorio.obtener(TIPO_FESTIVO);

        List<Calendario> dias = new ArrayList<>();
        LocalDate fecha = LocalDate.of(anio, 1, 1);
        while (fecha.getYear() == anio) {
            DayOfWeek diaSemana = fecha.getDayOfWeek();
            String nombreDia = NOMBRES_DIAS[diaSemana.getValue() - 1];

            if (mapaFestivos.containsKey(fecha)) {
                dias.add(new Calendario(null, fecha, festivo, mapaFestivos.get(fecha)));
            } else if (diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY) {
                dias.add(new Calendario(null, fecha, finSemana, nombreDia));
            } else {
                dias.add(new Calendario(null, fecha, laboral, nombreDia));
            }
            fecha = fecha.plusDays(1);
        }
        return dias;
    }
}
