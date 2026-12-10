package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EjemplarTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Ejemplar getEjemplarSample1() {
        return new Ejemplar().id(1L).codigoBarras("codigoBarras1").ubicacion("ubicacion1");
    }

    public static Ejemplar getEjemplarSample2() {
        return new Ejemplar().id(2L).codigoBarras("codigoBarras2").ubicacion("ubicacion2");
    }

    public static Ejemplar getEjemplarRandomSampleGenerator() {
        return new Ejemplar()
            .id(longCount.incrementAndGet())
            .codigoBarras(UUID.randomUUID().toString())
            .ubicacion(UUID.randomUUID().toString());
    }
}
