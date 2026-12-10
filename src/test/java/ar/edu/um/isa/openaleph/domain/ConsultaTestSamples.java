package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ConsultaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Consulta getConsultaSample1() {
        return new Consulta().id(1L).termino("termino1").duracionMs(1).cantidadTotal(1).cantidadFusionada(1);
    }

    public static Consulta getConsultaSample2() {
        return new Consulta().id(2L).termino("termino2").duracionMs(2).cantidadTotal(2).cantidadFusionada(2);
    }

    public static Consulta getConsultaRandomSampleGenerator() {
        return new Consulta()
            .id(longCount.incrementAndGet())
            .termino(UUID.randomUUID().toString())
            .duracionMs(intCount.incrementAndGet())
            .cantidadTotal(intCount.incrementAndGet())
            .cantidadFusionada(intCount.incrementAndGet());
    }
}
