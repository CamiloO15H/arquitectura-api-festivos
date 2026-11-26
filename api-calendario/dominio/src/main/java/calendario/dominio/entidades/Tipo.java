package calendario.dominio.entidades;

/**
 * Entidad de dominio: clasificacion de un dia (laboral, fin de semana o festivo).
 * Objeto puro, sin anotaciones de persistencia.
 */
public class Tipo {

    private Integer id;
    private String tipo;

    public Tipo() {
    }

    public Tipo(Integer id, String tipo) {
        this.id = id;
        this.tipo = tipo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
