package com.alura.literalura.principal;

import com.alura.literalura.dto.DatosAutor;
import com.alura.literalura.dto.DatosLibro;
import com.alura.literalura.dto.DatosRespuestaApi;
import com.alura.literalura.modelo.Autor;
import com.alura.literalura.modelo.Libro;
import com.alura.literalura.repositorio.AutorRepository;
import com.alura.literalura.repositorio.LibroRepository;
import com.alura.literalura.servicio.ConsumoAPI;
import com.alura.literalura.servicio.ConvierteDatos;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal {

	// identifica el teclado
    private final Scanner teclado = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();

    // crea una instancia de LibroRepository, 
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    //crea una clase principal que tma el libroRepository y el autorRepository
    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        int opcion = -1;

        while (opcion != 0) {
            String menu = """
                    
                    
                           BIENVENIDO A API LIBROS LIBRERIA ALURA 
                    >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<>
                    Elija la opción a través de su número:
                    """;
            System.out.print(menu);

            try {
                opcion = Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Esta opcion no es valida favor de ingresar numero.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Cerrando la aplicación..");
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.println("Nombre de libro que se debe buscar:");
        String titulo = teclado.nextLine().trim(); //quita espacios

        if (titulo.isEmpty()) {
            System.out.println("El título vacío.");
            return;
        }

        // consumoApi pasa a ser json, 
        String json = consumoAPI.buscarLibroPorTitulo(titulo);
        
        DatosRespuestaApi respuesta = conversor.obtenerDatos(json, DatosRespuestaApi.class);
        // si existe algun error manda una exepcion del tipo libro no encontrado
        if (respuesta.resultados() == null || respuesta.resultados().isEmpty()) {
            System.out.println("libro no encontrado");
            return;
        }
        // crea una instancia de datos libro 
        DatosLibro datosLibro = respuesta.resultados().get(0);
        // puede o no tener datos una clase opcional 
        Optional<Libro> libroExistente = libroRepository.findByTituloIgnoreCase(datosLibro.titulo());
        if (libroExistente.isPresent()) {
            System.out.println("El libro ya está registrado en la base de datos.");
            System.out.println(libroExistente.get());
            return;
        }

        Libro libro = new Libro(datosLibro);

        if (datosLibro.autores() != null && !datosLibro.autores().isEmpty()) {
            DatosAutor datosAutor = datosLibro.autores().get(0);
            													// ignorar mayusculas
            Optional<Autor> autorExistente = autorRepository.findByNombreIgnoreCase(datosAutor.nombre());
            // 
            Autor autor;
            if (autorExistente.isPresent()) {
                autor = autorExistente.get();
            } else {
                autor = new Autor(datosAutor);
                autor = autorRepository.save(autor);
            }

            libro.setAutor(autor);
            autor.getLibros().add(libro);
        }

        libroRepository.save(libro);
        System.out.println(libro);
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la BdDs.");
            return;
        }
        System.out.println("\n--- Libros obtenidos ---");
        libros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en la base de datos.");
            return;
        }
        System.out.println("\n--- AUTORES REGISTRADOS ---");
        autores.forEach(System.out::println);
    }

    private void listarAutoresVivosEnAnio() {
        System.out.println("Ingrese el año viviente del autor que desea buscar:");
        int anio;
        try {
            anio = Integer.parseInt(teclado.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Año no válido. Por favor ingrese un número entero.");
            return;
        }

        List<Autor> autores = autorRepository.buscarAutoresVivosEnAnio(anio);
        if (autores.isEmpty()) {
            System.out.println("No se encontraron autores vivos en el año " + anio + ".");
            return;
        }
        System.out.println("\n--- AUTORES VIVOS EN " + anio + " ---");
        autores.forEach(System.out::println);
    }

    private void listarLibrosPorIdioma() {
        String menuIdiomas = """
                Ingrese idioma para buscar los libros:
                ES - Español
                EN - Inglés
                FR - Francés
                PT - Portugués
                """;
        System.out.print(menuIdiomas);
        String idioma = teclado.nextLine().trim().toLowerCase();

        if (!idioma.equals("es") && !idioma.equals("en") && !idioma.equals("fr") && !idioma.equals("pt")) {
            System.out.println("Idioma no válido");
            return;
        }

        List<Libro> libros = libroRepository.findByIdiomaIgnoreCase(idioma);
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros en este idioma '" + idioma + "'.");
            return;
        }
        System.out.println("\n--- Los libros en el idioma son: " + idioma.toUpperCase() + " ---");
        libros.forEach(System.out::println);
    }
}
