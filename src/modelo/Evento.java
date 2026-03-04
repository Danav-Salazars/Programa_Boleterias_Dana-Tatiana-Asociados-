package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class Evento {

    private String nombre;
    private String lugar;
    private String patrocinador;
    private LocalDate fecha;
    private LocalTime hora;
    private ArrayList<Zona> zonas;
    private int totalBoletas;

    public Evento(String nombre, String lugar, String patrocinador,
                  LocalDate fecha, LocalTime hora) {
        this.nombre = nombre;
        this.lugar = lugar;
        this.patrocinador = patrocinador;
        this.fecha = fecha;
        this.hora = hora;
        this.zonas = new ArrayList<>();
        this.totalBoletas = 0;
    }

    public String getNombre() {
        return nombre;
    }

    public String getLugar() {
        return lugar;
    }

    public String getPatrocinador() {
        return patrocinador;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public ArrayList<Zona> getZonas() {
        return zonas;
    }

    public int getTotalBoletas() {
        return totalBoletas;
    }

    public void agregarZona(Zona zona) {
        zonas.add(zona);
        totalBoletas += zona.getDisponibles(); // suma automática
    }
}