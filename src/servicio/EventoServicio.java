package servicio;

import modelo.Evento;
import modelo.Zona;

import java.time.LocalDate;
import java.time.LocalTime;

public class EventoServicio {

    public Evento crearEvento(String nombre,
                              String lugar,
                              String patrocinador,
                              LocalDate fecha,
                              LocalTime hora,
                              int cantidadA,
                              int cantidadB,
                              int cantidadC) {

        Evento evento = new Evento(nombre, lugar, patrocinador, fecha, hora);

        Zona zonaA = new Zona("Zona A", cantidadA, 100.0);
        Zona zonaB = new Zona("Zona B", cantidadB, 70.0);
        Zona zonaC = new Zona("Zona C", cantidadC, 50.0);

        evento.agregarZona(zonaA);
        evento.agregarZona(zonaB);
        evento.agregarZona(zonaC);

        return evento;
    }
}