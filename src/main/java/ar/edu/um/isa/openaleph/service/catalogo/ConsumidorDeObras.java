package ar.edu.um.isa.openaleph.service.catalogo;

/**
 * Se avisa cada vez que aparece una obra, para poder mostrarla en el momento en que
 * se encuentra y no esperar a que terminen todas las fuentes.
 */
@FunctionalInterface
public interface ConsumidorDeObras {
    /**
     * @param obra la obra que acaba de aparecer o de cambiar
     */
    void onObra(ObraUnificada obra);
}
