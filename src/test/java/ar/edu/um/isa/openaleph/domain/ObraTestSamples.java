package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ObraTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Obra getObraSample1() {
        return new Obra()
            .id(1L)
            .titulo("titulo1")
            .tituloNormalizado("tituloNormalizado1")
            .anioOriginal(1)
            .sinopsis("sinopsis1")
            .portadaUrl("portadaUrl1");
    }

    public static Obra getObraSample2() {
        return new Obra()
            .id(2L)
            .titulo("titulo2")
            .tituloNormalizado("tituloNormalizado2")
            .anioOriginal(2)
            .sinopsis("sinopsis2")
            .portadaUrl("portadaUrl2");
    }

    public static Obra getObraRandomSampleGenerator() {
        return new Obra()
            .id(longCount.incrementAndGet())
            .titulo(UUID.randomUUID().toString())
            .tituloNormalizado(UUID.randomUUID().toString())
            .anioOriginal(intCount.incrementAndGet())
            .sinopsis(UUID.randomUUID().toString())
            .portadaUrl(UUID.randomUUID().toString());
    }
}
