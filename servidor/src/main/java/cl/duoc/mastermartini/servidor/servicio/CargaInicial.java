package cl.duoc.mastermartini.servidor.servicio;

import cl.duoc.mastermartini.servidor.entidad.Categoria;
import cl.duoc.mastermartini.servidor.entidad.Curso;
import cl.duoc.mastermartini.servidor.entidad.Producto;
import cl.duoc.mastermartini.servidor.entidad.Receta;
import cl.duoc.mastermartini.servidor.repositorio.CategoriaRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.CursoRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.ProductoRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.RecetaRepositorio;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lleno la base de datos la primera vez que arranca el servicio.
 *
 * Todo el contenido es ficticio, como exige el caso: nombres de insumos,
 * recetas y cursos son de ejemplo y no corresponden al catalogo real de la
 * empresa.
 */
@Component
public class CargaInicial implements CommandLineRunner {

    private final CategoriaRepositorio categorias;
    private final ProductoRepositorio productos;
    private final RecetaRepositorio recetas;
    private final CursoRepositorio cursos;

    private final Map<String, Categoria> porCategoria = new HashMap<>();
    private final Map<String, Producto> porProducto = new HashMap<>();
    private final Map<String, Receta> porReceta = new HashMap<>();

    public CargaInicial(CategoriaRepositorio categorias, ProductoRepositorio productos,
                        RecetaRepositorio recetas, CursoRepositorio cursos) {
        this.categorias = categorias;
        this.productos = productos;
        this.recetas = recetas;
        this.cursos = cursos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Si ya hay datos no vuelvo a cargarlos: la base vive en un archivo y
        // sobrevive entre arranques.
        if (categorias.count() > 0) {
            return;
        }
        cargarCategorias();
        cargarProductos();
        cargarRecetas();
        cargarCursos();
    }

    private void cargarCategorias() {
        crearCategoria("chocolateria", "Chocolateria", "Coberturas, templado, bomboneria y figuras.", "chocolate", 1);
        crearCategoria("pasteleria_vitrina", "Pasteleria de vitrina", "Tortas, tartaletas y porciones para exhibicion.", "torta", 2);
        crearCategoria("heladeria", "Heladeria", "Bases, sorbetes y helados de crema.", "helado", 3);
        crearCategoria("bolleria", "Bolleria", "Masas dulces fermentadas: berlines, donas y brioche.", "pan_dulce", 4);
        crearCategoria("masas_hoja", "Masas de hoja", "Hojaldre y laminados dulces y salados.", "hojaldre", 5);
        crearCategoria("galletas", "Galletas", "Galleteria de mantequilla, rellenas y decoradas.", "galleta", 6);
        crearCategoria("empanadas", "Empanadas", "Masas y rellenos para empanada de horno y frita.", "empanada", 7);
        crearCategoria("horneo", "Productos de horneo", "Panes y preparaciones de panaderia diaria.", "pan", 8);
        crearCategoria("vegetariano", "Vegetariano", "Preparaciones sin ingredientes de origen animal.", "hoja", 9);
    }

    private void crearCategoria(String codigo, String nombre, String descripcion, String icono, int orden) {
        porCategoria.put(codigo, categorias.save(new Categoria(codigo, nombre, descripcion, icono, orden)));
    }

    private void cargarProductos() {
        crearProducto("cobertura_semiamarga", "Cobertura semiamarga 58%", "Cobertura de alto contenido de cacao para templado y banado.", "Caja 5 kg", "Coberturas", "chocolateria");
        crearProducto("cobertura_leche", "Cobertura de leche 35%", "Cobertura dulce de leche para bombones y decoracion.", "Caja 5 kg", "Coberturas", "chocolateria");
        crearProducto("manteca_cacao", "Manteca de cacao en gotas", "Manteca pura para ajustar fluidez y brillo.", "Bolsa 1 kg", "Coberturas", "chocolateria");
        crearProducto("crema_avellana", "Crema de avellanas para relleno", "Relleno untuoso listo para usar, estable al corte.", "Balde 6 kg", "Rellenos", "chocolateria");
        crearProducto("premezcla_brownie", "Premezcla para brownie", "Premezcla de cacao para brownie de vitrina.", "Bolsa 10 kg", "Premezclas", "pasteleria_vitrina");
        crearProducto("gelatina_brillo", "Gelatina de brillo neutra", "Terminacion en frio que da brillo y protege la fruta.", "Balde 6 kg", "Terminaciones", "pasteleria_vitrina");
        crearProducto("base_helado", "Base neutra para helado", "Base en polvo para helado de crema, se disuelve en frio.", "Bolsa 2 kg", "Bases", "heladeria");
        crearProducto("pasta_frutilla", "Pasta concentrada de frutilla", "Pasta saborizante para helados y rellenos.", "Pote 3 kg", "Pastas", "heladeria");
        crearProducto("margarina_bolleria", "Margarina para bolleria", "Margarina plastica para masas dulces fermentadas.", "Caja 10 kg", "Grasas", "bolleria");
        crearProducto("margarina_hojaldre", "Margarina para hojaldre", "Margarina de alto punto de fusion para laminado.", "Caja 10 kg", "Grasas", "masas_hoja");
        crearProducto("mantequilla_galleta", "Mantequilla en pan para galleteria", "Mantequilla de trabajo para masas quebradas.", "Caja 10 kg", "Grasas", "galletas");
        crearProducto("premezcla_empanada", "Premezcla para masa de empanada", "Premezcla que entrega una masa elastica y facil de estirar.", "Bolsa 10 kg", "Premezclas", "empanadas");
        crearProducto("mejorador_pan", "Mejorador para pan de molde", "Mejorador que da volumen y alarga la frescura.", "Bolsa 1 kg", "Mejoradores", "horneo");
        crearProducto("levadura_seca", "Levadura seca instantanea", "Levadura de accion rapida para masas dulces y saladas.", "Caja 500 g", "Fermentos", "horneo");
        crearProducto("relleno_vegetal", "Relleno vegetal sabor vainilla", "Relleno sin ingredientes de origen animal, estable al horneo.", "Balde 6 kg", "Rellenos", "vegetariano");
        crearProducto("bebida_avena", "Bebida vegetal de avena para pasteleria", "Reemplaza la leche en masas y cremas.", "Caja 12 litros", "Bases", "vegetariano");
    }

    private void crearProducto(String codigo, String nombre, String descripcion, String formato,
                               String linea, String categoria) {
        porProducto.put(codigo, productos.save(
                new Producto(codigo, nombre, descripcion, formato, linea, porCategoria.get(categoria))));
    }

    private void cargarRecetas() {
        Receta bombon = nuevaReceta("bombon_relleno", "Bombon relleno de avellanas", "Bombon moldeado con cobertura semiamarga y relleno de crema de avellanas.", 90, "Intermedio", false, "chocolateria");
        bombon.agregarIngrediente("Cobertura semiamarga 58%, 1 kg");
        bombon.agregarIngrediente("Crema de avellanas, 400 g");
        bombon.agregarIngrediente("Manteca de cacao, 20 g");
        bombon.agregarPaso("Templa la cobertura", "Funde la cobertura a 45 grados, bajala a 27 sobre marmol y subela a 31 antes de moldear.");
        bombon.agregarPaso("Moldea la capa exterior", "Llena el molde de policarbonato, golpea para sacar burbujas y vacia el exceso.");
        bombon.agregarPaso("Rellena", "Deja cristalizar diez minutos y rellena hasta tres cuartos con la crema de avellanas.");
        bombon.agregarPaso("Cierra y desmolda", "Tapa con cobertura templada, raspa el excedente y enfria a 16 grados antes de desmoldar.");
        usar(bombon, "cobertura_semiamarga", "crema_avellana", "manteca_cacao");
        guardar(bombon);

        Receta tableta = nuevaReceta("tableta_leche", "Tableta de chocolate de leche", "Tableta moldeada con cobertura de leche y terminacion brillante.", 60, "Basico", false, "chocolateria");
        tableta.agregarIngrediente("Cobertura de leche 35%, 1 kg");
        tableta.agregarPaso("Funde y templa", "Lleva la cobertura a 43 grados y templala hasta 29 grados.");
        tableta.agregarPaso("Moldea", "Vierte en el molde de tableta y golpea para nivelar.");
        tableta.agregarPaso("Cristaliza", "Enfria a 16 grados durante treinta minutos y desmolda de un golpe seco.");
        usar(tableta, "cobertura_leche");
        guardar(tableta);

        Receta brownie = nuevaReceta("brownie_vitrina", "Brownie de vitrina en placa", "Brownie denso cortado en porciones para exhibicion diaria.", 70, "Basico", false, "pasteleria_vitrina");
        brownie.agregarIngrediente("Premezcla para brownie, 2 kg");
        brownie.agregarIngrediente("Huevo, 600 g");
        brownie.agregarIngrediente("Aceite, 400 g");
        brownie.agregarIngrediente("Agua, 300 g");
        brownie.agregarPaso("Mezcla", "Bate la premezcla con el huevo, el aceite y el agua durante tres minutos a velocidad media.");
        brownie.agregarPaso("Extiende", "Vacia en placa de 40 por 60 con papel y empareja a un centimetro y medio.");
        brownie.agregarPaso("Hornea", "Hornea a 180 grados por veinticinco minutos; debe quedar humedo al centro.");
        brownie.agregarPaso("Corta", "Enfria por completo antes de cortar en porciones de seis por seis.");
        usar(brownie, "premezcla_brownie");
        guardar(brownie);

        Receta tartaleta = nuevaReceta("tartaleta_frutas", "Tartaleta de frutas con brillo", "Tartaleta de masa quebrada con crema y fruta fresca abrillantada.", 120, "Intermedio", false, "pasteleria_vitrina");
        tartaleta.agregarIngrediente("Masa quebrada, 800 g");
        tartaleta.agregarIngrediente("Crema pastelera, 600 g");
        tartaleta.agregarIngrediente("Fruta de estacion, 500 g");
        tartaleta.agregarIngrediente("Gelatina de brillo, 200 g");
        tartaleta.agregarPaso("Forra los moldes", "Estira la masa a tres milimetros, forra los moldes y pincha la base.");
        tartaleta.agregarPaso("Hornea en blanco", "Hornea a 170 grados por dieciocho minutos hasta que tome color parejo.");
        tartaleta.agregarPaso("Rellena y decora", "Deja enfriar, rellena con crema pastelera y ordena la fruta.");
        tartaleta.agregarPaso("Abrillanta", "Pincela con la gelatina de brillo en frio para sellar la fruta.");
        usar(tartaleta, "gelatina_brillo", "mantequilla_galleta");
        guardar(tartaleta);

        Receta heladoCrema = nuevaReceta("helado_crema", "Helado de crema base blanca", "Base blanca de heladeria lista para saborizar.", 240, "Intermedio", false, "heladeria");
        heladoCrema.agregarIngrediente("Base neutra para helado, 300 g");
        heladoCrema.agregarIngrediente("Leche, 2 litros");
        heladoCrema.agregarIngrediente("Azucar, 400 g");
        heladoCrema.agregarPaso("Disuelve la base", "Mezcla la base con el azucar y disuelvela en la leche fria con minipimer.");
        heladoCrema.agregarPaso("Madura", "Deja la mezcla en frio a 4 grados durante cuatro horas.");
        heladoCrema.agregarPaso("Manteca", "Pasa por la mantecadora hasta alcanzar textura cremosa y lleva a vitrina.");
        usar(heladoCrema, "base_helado");
        guardar(heladoCrema);

        Receta sorbete = nuevaReceta("sorbete_frutilla", "Sorbete de frutilla", "Sorbete de fruta sin lacteos, de color intenso.", 200, "Basico", true, "heladeria");
        sorbete.agregarIngrediente("Pasta de frutilla, 400 g");
        sorbete.agregarIngrediente("Agua, 2 litros");
        sorbete.agregarIngrediente("Azucar, 500 g");
        sorbete.agregarPaso("Prepara el jarabe", "Calienta el agua con el azucar hasta disolver y enfria.");
        sorbete.agregarPaso("Incorpora la pasta", "Agrega la pasta de frutilla y mezcla hasta integrar.");
        sorbete.agregarPaso("Mantecado", "Mantecala y conserva a menos 14 grados.");
        usar(sorbete, "pasta_frutilla");
        guardar(sorbete);

        Receta berlin = nuevaReceta("berlin_crema", "Berlin relleno de crema", "Masa dulce fermentada, frita y rellena.", 180, "Intermedio", false, "bolleria");
        berlin.agregarIngrediente("Harina, 2 kg");
        berlin.agregarIngrediente("Margarina para bolleria, 300 g");
        berlin.agregarIngrediente("Levadura seca, 40 g");
        berlin.agregarIngrediente("Azucar, 300 g");
        berlin.agregarPaso("Amasa", "Amasa todos los ingredientes doce minutos hasta obtener una masa lisa.");
        berlin.agregarPaso("Fermenta", "Deja fermentar una hora en camara a 28 grados.");
        berlin.agregarPaso("Forma y fermenta de nuevo", "Bolea porciones de 60 gramos y fermenta cuarenta minutos.");
        berlin.agregarPaso("Frie y rellena", "Frie a 175 grados por lado y medio minuto, enfria y rellena con manga.");
        usar(berlin, "margarina_bolleria", "levadura_seca");
        guardar(berlin);

        Receta trenza = nuevaReceta("trenza_brioche", "Trenza de brioche", "Masa enriquecida trenzada para vitrina de desayuno.", 210, "Intermedio", false, "bolleria");
        trenza.agregarIngrediente("Harina, 2 kg");
        trenza.agregarIngrediente("Margarina para bolleria, 500 g");
        trenza.agregarIngrediente("Huevo, 400 g");
        trenza.agregarIngrediente("Levadura seca, 50 g");
        trenza.agregarPaso("Amasa en dos tiempos", "Amasa sin la grasa y agrega la margarina de a poco hasta integrar.");
        trenza.agregarPaso("Reposa en frio", "Deja la masa tapada en frio por una hora para poder trabajarla.");
        trenza.agregarPaso("Trenza", "Divide en tres cabos, trenza y coloca en molde.");
        trenza.agregarPaso("Fermenta y hornea", "Fermenta noventa minutos, pinta con huevo y hornea a 165 grados por treinta minutos.");
        usar(trenza, "margarina_bolleria", "levadura_seca");
        guardar(trenza);

        Receta hojaldre = nuevaReceta("hojaldre_base", "Masa de hoja basica", "Hojaldre de seis vueltas simples, base de toda la linea laminada.", 300, "Avanzado", true, "masas_hoja");
        hojaldre.agregarIngrediente("Harina, 2 kg");
        hojaldre.agregarIngrediente("Margarina para hojaldre, 1,2 kg");
        hojaldre.agregarIngrediente("Agua fria, 900 g");
        hojaldre.agregarIngrediente("Sal, 40 g");
        hojaldre.agregarPaso("Prepara el amasijo", "Mezcla harina, agua y sal sin desarrollar gluten y deja reposar en frio.");
        hojaldre.agregarPaso("Empasta", "Encierra la margarina en el amasijo y estira a un centimetro.");
        hojaldre.agregarPaso("Da las vueltas", "Realiza seis vueltas simples con veinte minutos de frio entre cada una.");
        hojaldre.agregarPaso("Reposa antes de usar", "Deja la masa en frio dos horas antes de cortar las piezas.");
        usar(hojaldre, "margarina_hojaldre");
        guardar(hojaldre);

        Receta palmera = nuevaReceta("palmera_azucar", "Palmeras de azucar", "Pieza clasica de hojaldre caramelizado.", 90, "Basico", true, "masas_hoja");
        palmera.agregarIngrediente("Masa de hoja, 1 kg");
        palmera.agregarIngrediente("Azucar granulada, 400 g");
        palmera.agregarPaso("Estira sobre azucar", "Estira la masa sobre azucar en vez de harina, a tres milimetros.");
        palmera.agregarPaso("Forma", "Pliega los extremos hacia el centro dos veces y cierra como libro.");
        palmera.agregarPaso("Corta y hornea", "Corta de un centimetro, separa bien en la lata y hornea a 190 grados hasta caramelizar.");
        usar(palmera, "margarina_hojaldre");
        guardar(palmera);

        Receta mantequilla = nuevaReceta("galleta_mantequilla", "Galleta de mantequilla", "Masa quebrada de corte para galleteria de vitrina.", 80, "Basico", false, "galletas");
        mantequilla.agregarIngrediente("Mantequilla, 600 g");
        mantequilla.agregarIngrediente("Azucar flor, 350 g");
        mantequilla.agregarIngrediente("Harina, 1 kg");
        mantequilla.agregarIngrediente("Huevo, 100 g");
        mantequilla.agregarPaso("Crema la mantequilla", "Bate la mantequilla con el azucar flor sin incorporar aire en exceso.");
        mantequilla.agregarPaso("Integra", "Agrega el huevo y luego la harina hasta formar la masa; no amases de mas.");
        mantequilla.agregarPaso("Enfria y corta", "Deja en frio una hora, estira a cuatro milimetros y corta.");
        mantequilla.agregarPaso("Hornea", "Hornea a 170 grados por doce minutos hasta que los bordes doren.");
        usar(mantequilla, "mantequilla_galleta");
        guardar(mantequilla);

        Receta alfajor = nuevaReceta("galleta_rellena", "Galleta rellena de chocolate", "Dos discos de masa quebrada unidos con relleno de avellanas.", 110, "Intermedio", false, "galletas");
        alfajor.agregarIngrediente("Masa quebrada, 1 kg");
        alfajor.agregarIngrediente("Crema de avellanas, 400 g");
        alfajor.agregarIngrediente("Cobertura semiamarga, 300 g");
        alfajor.agregarPaso("Corta los discos", "Corta discos de cuatro centimetros y hornea a 170 grados por once minutos.");
        alfajor.agregarPaso("Rellena", "Une de a dos con la crema de avellanas usando manga.");
        alfajor.agregarPaso("Termina", "Sumerge la mitad en cobertura templada y deja cristalizar sobre papel.");
        usar(alfajor, "crema_avellana", "cobertura_semiamarga", "mantequilla_galleta");
        guardar(alfajor);

        Receta empanadaPino = nuevaReceta("empanada_pino", "Empanada de pino de horno", "Empanada de horno con masa de premezcla y relleno de pino.", 120, "Intermedio", false, "empanadas");
        empanadaPino.agregarIngrediente("Premezcla para masa de empanada, 2 kg");
        empanadaPino.agregarIngrediente("Agua tibia, 800 g");
        empanadaPino.agregarIngrediente("Carne de vacuno molida, 1 kg");
        empanadaPino.agregarIngrediente("Cebolla, 1,5 kg");
        empanadaPino.agregarIngrediente("Huevo duro y aceituna");
        empanadaPino.agregarPaso("Prepara el pino", "Sofrie la cebolla en cubos pequenos, agrega la carne y condimenta; deja enfriar.");
        empanadaPino.agregarPaso("Arma la masa", "Mezcla la premezcla con el agua tibia y amasa hasta obtener una masa elastica.");
        empanadaPino.agregarPaso("Arma las empanadas", "Estira discos de quince centimetros, rellena y cierra con pliegue.");
        empanadaPino.agregarPaso("Hornea", "Pinta con huevo y hornea a 200 grados por veinte minutos.");
        empanadaPino.asignarVideo("BaqZU8LIClc", "Empanada de pino chilena, receta completa", "Video tecnico de referencia", "");
        usar(empanadaPino, "premezcla_empanada");
        guardar(empanadaPino);

        Receta empanadaQueso = nuevaReceta("empanada_queso", "Empanada frita de queso", "Empanada frita de masa delgada y queso fundente.", 75, "Basico", false, "empanadas");
        empanadaQueso.agregarIngrediente("Premezcla para masa de empanada, 1 kg");
        empanadaQueso.agregarIngrediente("Agua tibia, 400 g");
        empanadaQueso.agregarIngrediente("Queso mantecoso, 800 g");
        empanadaQueso.agregarPaso("Prepara la masa", "Mezcla la premezcla con el agua y deja reposar quince minutos.");
        empanadaQueso.agregarPaso("Arma", "Estira a dos milimetros, corta discos y coloca un baston de queso.");
        empanadaQueso.agregarPaso("Frie", "Sella con tenedor y frie a 180 grados hasta dorar por ambos lados.");
        usar(empanadaQueso, "premezcla_empanada");
        guardar(empanadaQueso);

        Receta panMolde = nuevaReceta("pan_molde", "Pan de molde blanco", "Pan de molde de miga cerrada para sandwich.", 200, "Basico", false, "horneo");
        panMolde.agregarIngrediente("Harina, 3 kg");
        panMolde.agregarIngrediente("Mejorador para pan de molde, 30 g");
        panMolde.agregarIngrediente("Levadura seca, 45 g");
        panMolde.agregarIngrediente("Agua, 1,8 litros");
        panMolde.agregarPaso("Amasa", "Amasa catorce minutos hasta lograr buen desarrollo de gluten.");
        panMolde.agregarPaso("Divide y bolea", "Divide en piezas de 600 gramos, bolea y deja reposar veinte minutos.");
        panMolde.agregarPaso("Forma y fermenta", "Forma los panes, coloca en molde y fermenta hasta que lleguen al borde.");
        panMolde.agregarPaso("Hornea", "Hornea a 190 grados por treinta y cinco minutos y desmolda caliente.");
        usar(panMolde, "mejorador_pan", "levadura_seca");
        guardar(panMolde);

        Receta ciabatta = nuevaReceta("pan_ciabatta", "Ciabatta de alta hidratacion", "Pan de miga abierta y corteza crujiente.", 300, "Avanzado", true, "horneo");
        ciabatta.agregarIngrediente("Harina, 2 kg");
        ciabatta.agregarIngrediente("Agua, 1,6 litros");
        ciabatta.agregarIngrediente("Levadura seca, 10 g");
        ciabatta.agregarIngrediente("Sal, 40 g");
        ciabatta.agregarPaso("Prepara el prefermento", "Mezcla un tercio de la harina con agua y la levadura; deja doce horas.");
        ciabatta.agregarPaso("Amasa con pliegues", "Integra el resto y trabaja con pliegues cada treinta minutos, tres veces.");
        ciabatta.agregarPaso("Corta y hornea", "Vuelca sobre harina, corta rectangulos y hornea a 230 grados con vapor.");
        usar(ciabatta, "levadura_seca");
        guardar(ciabatta);

        Receta queque = nuevaReceta("queque_vegano", "Queque vegano de vainilla", "Queque sin huevo ni lacteos, con bebida de avena.", 85, "Basico", true, "vegetariano");
        queque.agregarIngrediente("Harina, 1 kg");
        queque.agregarIngrediente("Bebida vegetal de avena, 700 ml");
        queque.agregarIngrediente("Aceite, 300 g");
        queque.agregarIngrediente("Azucar, 600 g");
        queque.agregarPaso("Mezcla los secos", "Junta la harina, el azucar y el polvo de hornear en un bol.");
        queque.agregarPaso("Agrega los liquidos", "Incorpora la bebida de avena y el aceite; mezcla sin batir de mas.");
        queque.agregarPaso("Hornea", "Vacia en molde y hornea a 175 grados por cuarenta minutos.");
        usar(queque, "bebida_avena");
        guardar(queque);

        Receta tartaVegana = nuevaReceta("tarta_vegetal", "Tarta vegetal de vainilla", "Tarta de vitrina con relleno vegetal, apta para dieta vegetariana.", 140, "Intermedio", true, "vegetariano");
        tartaVegana.agregarIngrediente("Masa sin lacteos, 800 g");
        tartaVegana.agregarIngrediente("Relleno vegetal sabor vainilla, 900 g");
        tartaVegana.agregarIngrediente("Fruta de estacion, 400 g");
        tartaVegana.agregarPaso("Forra y hornea", "Forra el molde con la masa y hornea en blanco a 170 grados por veinte minutos.");
        tartaVegana.agregarPaso("Rellena", "Deja enfriar y rellena con el relleno vegetal usando manga.");
        tartaVegana.agregarPaso("Decora", "Ordena la fruta encima y lleva a frio una hora antes de exhibir.");
        usar(tartaVegana, "relleno_vegetal", "bebida_avena");
        guardar(tartaVegana);
    }

    private Receta nuevaReceta(String codigo, String titulo, String descripcion, int minutos,
                               String dificultad, boolean vegetariana, String categoria) {
        return new Receta(codigo, titulo, descripcion, minutos, dificultad, vegetariana,
                porCategoria.get(categoria));
    }

    private void usar(Receta receta, String... codigosProducto) {
        for (String codigo : codigosProducto) {
            receta.agregarProducto(porProducto.get(codigo));
        }
    }

    private void guardar(Receta receta) {
        porReceta.put(receta.getCodigo(), recetas.save(receta));
    }

    private void cargarCursos() {
        Curso choco = new Curso("curso_chocolateria", "Chocolateria desde el templado",
                "Ruta completa de chocolateria: curva de temperatura, moldeado y bomboneria rellena.",
                "Basico", porCategoria.get("chocolateria"));
        choco.agregarClase("La curva de templado", "Por que se templa el chocolate y como medir cada etapa.", null);
        choco.agregarClase("Tableta moldeada", "Primera pieza moldeada para fijar la tecnica.", porReceta.get("tableta_leche"));
        choco.agregarClase("Bombon relleno", "Capa exterior, relleno y cierre sin fugas.", porReceta.get("bombon_relleno"));
        cursos.save(choco);

        Curso vitrina = new Curso("curso_vitrina", "Pasteleria de vitrina",
                "Piezas de rotacion diaria pensadas para exhibicion y venta por porcion.",
                "Intermedio", porCategoria.get("pasteleria_vitrina"));
        vitrina.agregarClase("Brownie en placa", "Rendimiento, corte y conservacion.", porReceta.get("brownie_vitrina"));
        vitrina.agregarClase("Tartaleta de frutas", "Masa, crema y abrillantado.", porReceta.get("tartaleta_frutas"));
        cursos.save(vitrina);

        Curso masas = new Curso("curso_masas", "Masas de hoja y bolleria",
                "Laminado y masas fermentadas dulces, de la teoria a la vitrina.",
                "Intermedio", porCategoria.get("masas_hoja"));
        masas.agregarClase("Hojaldre de seis vueltas", "Empaste, vueltas y reposos.", porReceta.get("hojaldre_base"));
        masas.agregarClase("Palmeras de azucar", "Aprovechamiento del recorte de hojaldre.", porReceta.get("palmera_azucar"));
        masas.agregarClase("Berlines rellenos", "Fermentacion y fritura controlada.", porReceta.get("berlin_crema"));
        cursos.save(masas);

        Curso empanada = new Curso("curso_empanadas", "Empanadas de horno y fritas",
                "Masa, relleno y cierre para produccion de empanada en volumen.",
                "Basico", porCategoria.get("empanadas"));
        empanada.agregarClase("Empanada de pino", "Pino frio, armado y horneado.", porReceta.get("empanada_pino"));
        empanada.agregarClase("Empanada frita de queso", "Masa delgada y fritura.", porReceta.get("empanada_queso"));
        cursos.save(empanada);

        Curso vegetariano = new Curso("curso_vegetariano", "Pasteleria vegetariana",
                "Reemplazos de huevo y lacteos manteniendo textura y rendimiento de vitrina.",
                "Basico", porCategoria.get("vegetariano"));
        vegetariano.agregarClase("Queque sin huevo ni lacteos", "Como reemplazar sin perder miga.", porReceta.get("queque_vegano"));
        vegetariano.agregarClase("Tarta con relleno vegetal", "Relleno estable y terminacion.", porReceta.get("tarta_vegetal"));
        vegetariano.agregarClase("Sorbete de fruta", "Postre frio sin lacteos.", porReceta.get("sorbete_frutilla"));
        cursos.save(vegetariano);
    }
}
