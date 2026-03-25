package servicio;

import modelo.Evento;
import modelo.Zona;

import java.time.LocalDate;
import java.time.LocalTime;

public class EventoServicio {

    public Evento crearEvento(String nombre,
                              String lugar,
                              String patrocinador,
                              String tipoEvento,
                              LocalDate fecha,
                              LocalTime hora,
                              int cantidadA,
                              int cantidadB,
                              int cantidadC) {

        Evento evento = new Evento(nombre, lugar, patrocinador, tipoEvento, fecha, hora);

        // Precios requeridos: A=$200.000, B=$100.000, C=$50.000
        Zona zonaA = new Zona("Localidad A", cantidadA, 200000.0);
        Zona zonaB = new Zona("Localidad B", cantidadB, 100000.0);
        Zona zonaC = new Zona("Localidad C", cantidadC, 50000.0);

        evento.agregarZona(zonaA);
        evento.agregarZona(zonaB);
        evento.agregarZona(zonaC);

        return evento;
    }
}
