package ar.edu.um.isa.openaleph.service.catalogo;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Las reglas de comparacion del portal: que dos titulos son el mismo titulo y que dos
 * autores son el mismo autor. Son las reglas de la spec 001.
 *
 * El titulo canonico es el titulo al que se le quitan las diferencias que no
 * identifican una obra: las mayusculas, las tildes, los articulos del idioma y los
 * calificativos que el catalogo le agrega para describir la edicion.
 *
 * El autor canonico es el apellido junto con la inicial del nombre. Como los catalogos
 * escriben los apellidos de varias maneras, dos apellidos se consideran el mismo cuando
 * se diferencian en dos letras o menos y comparten la inicial.
 */
public class Normalizador {

    /** Los articulos que no distinguen una obra de otra. */
    private static final Set<String> ARTICULOS = Set.of(
        "el",
        "la",
        "los",
        "las",
        "un",
        "una",
        "unos",
        "unas",
        "de",
        "del",
        "y",
        "e",
        "le",
        "les",
        "the",
        "of",
        "a",
        "an"
    );

    /** Los calificativos que el catalogo le agrega a los titulos para describir la edicion. */
    private static final List<Pattern> ADORNOS = List.of(
        Pattern.compile("\\(\\s*ilustrad[oa]s?\\s*\\)"),
        Pattern.compile("\\(\\s*edicion\\s+ilustrada\\s*\\)"),
        Pattern.compile("\\(\\s*edicion\\s+\\d+\\s*\\)"),
        Pattern.compile("\\bn[.ºo]?\\s*edicion\\b"),
        Pattern.compile("\\b\\d+\\s*[.,]?\\s*edicion\\b"),
        Pattern.compile("\\bnueva\\s+edicion\\b"),
        Pattern.compile("\\by\\s+otros\\s+relatos?\\b"),
        Pattern.compile("\\by\\s+otros\\s+cuentos?\\b"),
        Pattern.compile("\\bvolumen\\s+\\d+"),
        Pattern.compile("\\btomo\\s+\\d+"),
        Pattern.compile("\\bparte\\s+\\d+")
    );

    /** Cuantas letras puede tener de diferencia un apellido para ser el mismo. */
    private static final int DISTANCIA_MAXIMA = 2;

    /**
     * El titulo canonico de un titulo.
     *
     * @param titulo el titulo tal como lo escribe la fuente
     * @return el titulo canonico, vacio si el titulo no se puede identificar
     */
    public String tituloCanonico(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return "";
        }

        // Los adornos se quitan antes que los articulos: "y otros relatos" tiene que
        // reconocerse entero, y si se quitaran los articulos primero quedaria "otros relatos".
        // Tambien se quitan antes que los signos, porque los adornos los traen encima.
        String base = sinAcentos(titulo);
        for (Pattern adorno : ADORNOS) {
            base = adorno.matcher(base).replaceAll(" ");
        }

        return Arrays.stream(sinSignos(base).split("\\s+"))
            .filter(palabra -> !palabra.isEmpty() && !ARTICULOS.contains(palabra))
            .reduce((a, b) -> a + " " + b)
            .orElse("");
    }

    /**
     * El autor canonico de un autor.
     *
     * @param autor el autor tal como lo escribe la fuente
     * @return el autor canonico, vacio si el autor no se puede identificar
     */
    public String autorCanonico(String autor) {
        if (autor == null || autor.isBlank()) {
            return "";
        }
        // De varios autores se toma el primero, que es el principal. Los catalogos los
        // escriben separados por barra, punto y coma, barra vertical o "y".
        String primero = autor.split("/|;|\\||&")[0].trim();
        if (primero.isEmpty()) {
            return "";
        }

        // Si el autor viene en otro alfabeto no se puede identificar: queda vacio y la
        // obra no se une con ninguna otra.
        if (!esAlfabetoLatino(primero)) {
            return "";
        }

        // "Dostoyevsky, Fyodor": el apellido va antes de la coma.
        String[] partes = primero.split(",");
        String apellido;
        String nombre;
        if (partes.length > 1) {
            apellido = partes[0].trim();
            nombre = partes[1].trim();
        } else {
            // Sin coma, el apellido es la ultima palabra y el nombre es lo que va antes.
            String[] palabras = sinSignos(sinAcentos(primero)).split("\\s+");
            if (palabras.length == 0 || palabras[0].isEmpty()) {
                return "";
            }
            apellido = palabras[palabras.length - 1];
            nombre = palabras.length > 1 ? palabras[0] : "";
        }

        String[] palabrasApellido = sinSignos(sinAcentos(apellido)).split("\\s+");
        if (palabrasApellido.length == 0 || palabrasApellido[0].isEmpty()) {
            return "";
        }
        String apellidoNormalizado = palabrasApellido[palabrasApellido.length - 1].toLowerCase(Locale.ROOT);

        if (nombre.isEmpty()) {
            return apellidoNormalizado;
        }
        String[] palabrasNombre = sinSignos(sinAcentos(nombre)).split("\\s+");
        String inicial = palabrasNombre[0].isEmpty() ? "" : palabrasNombre[0].substring(0, 1).toLowerCase(Locale.ROOT);
        return apellidoNormalizado + "," + inicial;
    }

    /**
     * Si dos autores canonicos son el mismo autor.
     *
     * @param uno primer autor canonico
     * @param otro segundo autor canonico
     * @return true si son el mismo autor
     */
    public boolean autoresCompatibles(String uno, String otro) {
        if (uno == null || otro == null || uno.isEmpty() || otro.isEmpty()) {
            return false;
        }
        if (uno.equals(otro)) {
            return true;
        }
        String[] partesUno = uno.split(",");
        String[] partesOtro = otro.split(",");
        if (partesUno.length < 2 || partesOtro.length < 2) {
            return false;
        }
        if (!partesUno[1].equals(partesOtro[1])) {
            return false;
        }
        return distancia(partesUno[0], partesOtro[0]) <= DISTANCIA_MAXIMA;
    }

    /** Cuantas letras hay que cambiar para pasar de una palabra a la otra. */
    static int distancia(String una, String otra) {
        int[][] tabla = new int[una.length() + 1][otra.length() + 1];
        for (int i = 0; i <= una.length(); i++) {
            tabla[i][0] = i;
        }
        for (int j = 0; j <= otra.length(); j++) {
            tabla[0][j] = j;
        }
        for (int i = 1; i <= una.length(); i++) {
            for (int j = 1; j <= otra.length(); j++) {
                int costo = una.charAt(i - 1) == otra.charAt(j - 1) ? 0 : 1;
                tabla[i][j] = Math.min(Math.min(tabla[i - 1][j] + 1, tabla[i][j - 1] + 1), tabla[i - 1][j - 1] + costo);
            }
        }
        return tabla[una.length()][otra.length()];
    }

    /** El texto en minusculas y sin tildes, conservando los signos. */
    private static String sinAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", " ")
            .trim();
    }

    /** El texto con solo letras y numeros. */
    private static String sinSignos(String texto) {
        return texto.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    /** Si el texto esta escrito en el alfabeto latino. */
    private static boolean esAlfabetoLatino(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            // Las letras acentuadas van hasta 0x24F y son latinas. A partir de ahi esta
            // el cirilico, el griego y demas, que no sabemos identificar.
            if (Character.isLetter(c) && c > 0x24F) {
                return false;
            }
        }
        return true;
    }

    /**
     * Metodo sin test, agregado a proposito para comprobar que el gate de
     * cobertura se pone rojo. Se saca en el commit siguiente.
     */
    public String sinTest(String valor) {
        System.out.println("prueba del gate de arquitectura");
        return valor + valor;
    }

    /**
     * Otro metodo sin test, agregado a proposito para comprobar que el gate de
     * cobertura se pone rojo. Se saca en el commit siguiente.
     */
    public String sinTestDos(String valor) {
        System.out.println("prueba del gate de arquitectura");
        return valor.trim();
    }
}
