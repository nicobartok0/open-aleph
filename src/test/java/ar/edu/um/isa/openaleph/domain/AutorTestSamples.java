package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class AutorTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Autor getAutorSample1() {
        return new Autor().id(1L).nombre("nombre1").nombreNormalizado("nombreNormalizado1").anioNacimiento(1).anioFallecimiento(1);
    }

    public static Autor getAutorSample2() {
        return new Autor().id(2L).nombre("nombre2").nombreNormalizado("nombreNormalizado2").anioNacimiento(2).anioFallecimiento(2);
    }

    public static Autor getAutorRandomSampleGenerator() {
        return new Autor()
            .id(longCount.incrementAndGet())
            .nombre(UUID.randomUUID().toString())
            .nombreNormalizado(UUID.randomUUID().toString())
            .anioNacimiento(intCount.incrementAndGet())
            .anioFallecimiento(intCount.incrementAndGet());
    }
}
