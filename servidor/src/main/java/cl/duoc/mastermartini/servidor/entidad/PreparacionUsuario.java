package cl.duoc.mastermartini.servidor.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/**
 * Guardo en que paso de una receta va cada usuario. Es la tabla que sostiene la
 * escritura desde la app: el "SET preparacion" del diagrama.
 */
@Entity
@Table(name = "preparacion_usuario",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario", "receta_codigo"}))
public class PreparacionUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifico al usuario con un texto ficticio; el caso prohibe datos reales.
    @Column(nullable = false, length = 80)
    private String usuario;

    @Column(name = "receta_codigo", nullable = false, length = 60)
    private String recetaCodigo;

    @Column(nullable = false)
    private int pasoActual;

    @Column(nullable = false)
    private boolean completada;

    @Column(nullable = false)
    private Instant actualizado;

    protected PreparacionUsuario() {
    }

    public PreparacionUsuario(String usuario, String recetaCodigo) {
        this.usuario = usuario;
        this.recetaCodigo = recetaCodigo;
        this.pasoActual = 0;
        this.completada = false;
        this.actualizado = Instant.now();
    }

    /** Dejo el avance en el paso indicado y anoto la hora del cambio. */
    public void registrarAvance(int pasoActual, boolean completada) {
        this.pasoActual = pasoActual;
        this.completada = completada;
        this.actualizado = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getRecetaCodigo() {
        return recetaCodigo;
    }

    public int getPasoActual() {
        return pasoActual;
    }

    public boolean isCompletada() {
        return completada;
    }

    public Instant getActualizado() {
        return actualizado;
    }
}
