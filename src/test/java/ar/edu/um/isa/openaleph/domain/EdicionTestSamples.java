package ar.edu.um.isa.openaleph.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class EdicionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static Edicion getEdicionSample1() {
        return new Edicion()
            .id(1L)
            .isbn("isbn1")
            .editorial("editorial1")
            .anioEdicion(1)
            .paginas(1)
            .idRemoto("idRemoto1")
            .enlaceLectura("enlaceLectura1");
    }

    public static Edicion getEdicionSample2() {
        return new Edicion()
            .id(2L)
            .isbn("isbn2")
            .editorial("editorial2")
            .anioEdicion(2)
            .paginas(2)
            .idRemoto("idRemoto2")
            .enlaceLectura("enlaceLectura2");
    }

    public static Edicion getEdicionRandomSampleGenerator() {
        return new Edicion()
            .id(longCount.incrementAndGet())
            .isbn(UUID.randomUUID().toString())
            .editorial(UUID.randomUUID().toString())
            .anioEdicion(intCount.incrementAndGet())
            .paginas(intCount.incrementAndGet())
            .idRemoto(UUID.randomUUID().toString())
            .enlaceLectura(UUID.randomUUID().toString());
    }
}
