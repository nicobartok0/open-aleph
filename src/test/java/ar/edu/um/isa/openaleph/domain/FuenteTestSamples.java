package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class FuenteTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Fuente getFuenteSample1() {
        return new Fuente().id(1L).nombre("nombre1").apiUrl("apiUrl1").timeoutMs(1);
    }

    public static Fuente getFuenteSample2() {
        return new Fuente().id(2L).nombre("nombre2").apiUrl("apiUrl2").timeoutMs(2);
    }

    public static Fuente getFuenteRandomSampleGenerator() {
        return new Fuente()
            .id(longCount.incrementAndGet())
            .nombre(UUID.randomUUID().toString())
            .apiUrl(UUID.randomUUID().toString())
            .timeoutMs(intCount.incrementAndGet());
    }
}
