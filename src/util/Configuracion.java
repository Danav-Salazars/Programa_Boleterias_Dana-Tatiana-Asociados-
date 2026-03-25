package util;

import java.io.FileInputStream;
import java.util.Properties;

public class Configuracion {

    /**
     * Lee las horas máximas de reserva desde config.properties.
     * Si no existe el archivo o hay error, retorna 24 horas por defecto.
     */
    public static long horasReserva() {
        try {
            Properties p = new Properties();
            p.load(new FileInputStream("config.properties"));
            return Long.parseLong(p.getProperty("horas_reserva", "24"));
        } catch (Exception e) {
            return 24;
        }
    }
}
