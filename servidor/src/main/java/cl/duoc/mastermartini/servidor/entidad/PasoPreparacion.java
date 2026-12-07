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
 * Represento un paso de la preparacion de una receta. Guardo el orden para que
 * la app los muestre siempre en la misma secuencia.
 */
@Entity
@Table(name = "paso_preparacion")
public class PasoPreparacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private Receta receta;

    @Column(nullable = false)
    private int orden;

    @Column(nullable = false, length = 140)
    private String titulo;

    @Column(nullable = false, length = 600)
    private String detalle;

    protected PasoPreparacion() {
    }

    PasoPreparacion(Receta receta, int orden, String titulo, String detalle) {
        this.receta = receta;
        this.orden = orden;
        this.titulo = titulo;
        this.detalle = detalle;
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

    public String getDetalle() {
        return detalle;
    }
}
