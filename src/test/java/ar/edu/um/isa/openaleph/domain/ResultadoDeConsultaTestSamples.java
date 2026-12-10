package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ResultadoDeConsultaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static ResultadoDeConsulta getResultadoDeConsultaSample1() {
        return new ResultadoDeConsulta().id(1L).idRemoto("idRemoto1").tituloCrudo("tituloCrudo1").autorCrudo("autorCrudo1").anioCrudo(1);
    }

    public static ResultadoDeConsulta getResultadoDeConsultaSample2() {
        return new ResultadoDeConsulta().id(2L).idRemoto("idRemoto2").tituloCrudo("tituloCrudo2").autorCrudo("autorCrudo2").anioCrudo(2);
    }

    public static ResultadoDeConsulta getResultadoDeConsultaRandomSampleGenerator() {
        return new ResultadoDeConsulta()
            .id(longCount.incrementAndGet())
            .idRemoto(UUID.randomUUID().toString())
            .tituloCrudo(UUID.randomUUID().toString())
            .autorCrudo(UUID.randomUUID().toString())
            .anioCrudo(intCount.incrementAndGet());
    }
}
