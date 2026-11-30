package cl.duoc.mastermartini.servidor.modelo;

// Describo el video de apoyo de una receta: identificador de YouTube, título, canal y duración.
public record VideoReceta(String youtubeId, String titulo, String canal, String duracion) {
}
