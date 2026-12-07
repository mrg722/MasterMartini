package cl.duoc.mastermartini.servidor.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Represento un insumo del catalogo de Master Martini. Es la pieza comercial
 * del caso: las recetas existen para mostrar estos productos.
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Column(nullable = false, length = 140)
    private String nombre;

    @Column(length = 400)
    private String descripcion;

    // Describo como se vende el insumo, por ejemplo "Caja de 5 kg".
    @Column(length = 80)
    private String formato;

    // Dejo la linea comercial a la que pertenece, por ejemplo "Coberturas".
    @Column(length = 80)
    private String linea;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    protected Producto() {
    }

    public Producto(String codigo, String nombre, String descripcion, String formato,
                    String linea, Categoria categoria) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.formato = formato;
        this.linea = linea;
        this.categoria = categoria;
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

    public String getFormato() {
        return formato;
    }

    public String getLinea() {
        return linea;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
