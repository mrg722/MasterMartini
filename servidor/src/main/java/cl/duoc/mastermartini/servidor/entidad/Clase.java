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
 * Represento una clase dentro de un curso. Puede estar enlazada a una receta
 * del catalogo para que el alumno salte a la ficha completa.
 */
@Entity
@Table(name = "clase")
public class Clase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(nullable = false)
    private int orden;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(length = 400)
    private String descripcion;

    // Queda en null cuando la clase es teorica y no tiene receta asociada.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "receta_id")
    private Receta receta;

    protected Clase() {
    }

    Clase(Curso curso, int orden, String titulo, String descripcion, Receta receta) {
        this.curso = curso;
        this.orden = orden;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.receta = receta;
    }

    public Long getId() {
        return id;
    }

    public int getOrden() {
        return orden;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Receta getReceta() {
        return receta;
    }
}
