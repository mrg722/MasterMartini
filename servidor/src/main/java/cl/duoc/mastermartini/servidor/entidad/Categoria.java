package cl.duoc.mastermartini.servidor.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represento una especialidad del catalogo de Master Martini: chocolateria,
 * pasteleria de vitrina, heladeria y las demas que nombra el caso.
 *
 * Soy una tabla de la base de datos, no un objeto de pantalla.
 */
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Uso un codigo estable para que la app no dependa del identificador numerico.
    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 400)
    private String descripcion;

    // Guardo el nombre del icono que la app debe mostrar junto a la categoria.
    @Column(length = 40)
    private String icono;

    // Me sirve para ordenar las categorias siempre igual en la app.
    @Column(nullable = false)
    private int orden;

    protected Categoria() {
    }

    public Categoria(String codigo, String nombre, String descripcion, String icono, int orden) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.icono = icono;
        this.orden = orden;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIcono() {
        return icono;
    }

    public int getOrden() {
        return orden;
    }
}
