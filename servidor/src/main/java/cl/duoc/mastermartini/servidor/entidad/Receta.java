package cl.duoc.mastermartini.servidor.entidad;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Represento una receta tecnica del catalogo. Pertenece a una especialidad,
 * usa insumos de la marca y tiene sus pasos de preparacion.
 */
@Entity
@Table(name = "receta")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(length = 500)
    private String descripcion;

    // Tiempo total de preparacion en minutos.
    @Column(nullable = false)
    private int minutos;

    @Column(nullable = false, length = 20)
    private String dificultad;

    // Marco las recetas aptas para cocina vegetariana para poder filtrarlas.
    @Column(nullable = false)
    private boolean vegetariana;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Guardo el video tecnico cuando existe; queda vacio mientras el socio
    // formador no entregue el material audiovisual.
    @Column(length = 40)
    private String videoYoutubeId;

    @Column(length = 160)
    private String videoTitulo;

    @Column(length = 120)
    private String videoCanal;

    @Column(length = 20)
    private String videoDuracion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "receta_ingrediente", joinColumns = @JoinColumn(name = "receta_id"))
    @Column(name = "ingrediente", length = 200)
    private List<String> ingredientes = new ArrayList<>();

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.EAGER)
    @OrderBy("orden ASC")
    private List<PasoPreparacion> pasos = new ArrayList<>();

    // Una receta usa varios insumos y un insumo aparece en varias recetas.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "receta_producto",
            joinColumns = @JoinColumn(name = "receta_id"),
            inverseJoinColumns = @JoinColumn(name = "producto_id"))
    private List<Producto> productos = new ArrayList<>();

    protected Receta() {
    }

    public Receta(String codigo, String titulo, String descripcion, int minutos,
                  String dificultad, boolean vegetariana, Categoria categoria) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.minutos = minutos;
        this.dificultad = dificultad;
        this.vegetariana = vegetariana;
        this.categoria = categoria;
    }

    /** Dejo registrado el video tecnico de la receta. */
    public void asignarVideo(String youtubeId, String titulo, String canal, String duracion) {
        this.videoYoutubeId = youtubeId;
        this.videoTitulo = titulo;
        this.videoCanal = canal;
        this.videoDuracion = duracion;
    }

    /** Agrego un paso al final de la preparacion y le pongo el numero que le toca. */
    public void agregarPaso(String titulo, String detalle) {
        pasos.add(new PasoPreparacion(this, pasos.size() + 1, titulo, detalle));
    }

    public void agregarIngrediente(String ingrediente) {
        ingredientes.add(ingrediente);
    }

    public void agregarProducto(Producto producto) {
        productos.add(producto);
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getMinutos() {
        return minutos;
    }

    public String getDificultad() {
        return dificultad;
    }

    public boolean isVegetariana() {
        return vegetariana;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getVideoYoutubeId() {
        return videoYoutubeId;
    }

    public String getVideoTitulo() {
        return videoTitulo;
    }

    public String getVideoCanal() {
        return videoCanal;
    }

    public String getVideoDuracion() {
        return videoDuracion;
    }

    public List<String> getIngredientes() {
        return ingredientes;
    }

    public List<PasoPreparacion> getPasos() {
        return pasos;
    }

    public List<Producto> getProductos() {
        return productos;
    }
}
