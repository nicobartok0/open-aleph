package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PrestamoTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Prestamo getPrestamoSample1() {
        return new Prestamo().id(1L).notas("notas1");
    }

    public static Prestamo getPrestamoSample2() {
        return new Prestamo().id(2L).notas("notas2");
    }

    public static Prestamo getPrestamoRandomSampleGenerator() {
        return new Prestamo().id(longCount.incrementAndGet()).notas(UUID.randomUUID().toString());
    }
}
