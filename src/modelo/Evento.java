package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class Evento {

    private String nombre;
    private String lugar;
    private String patrocinador;
    private String tipoEvento;
    private LocalDate fecha;
    private LocalTime hora;
    private ArrayList<Zona> zonas;
    private int totalBoletas;

    public Evento(String nombre, String lugar, String patrocinador,
                  String tipoEvento, LocalDate fecha, LocalTime hora) {
        this.nombre = nombre;
        this.lugar = lugar;
        this.patrocinador = patrocinador;
        this.tipoEvento = tipoEvento;
        this.fecha = fecha;
        this.hora = hora;
        this.zonas = new ArrayList<>();
        this.totalBoletas = 0;
    }

    public String getNombre()       { return nombre; }
    public String getLugar()        { return lugar; }
    public String getPatrocinador() { return patrocinador; }
    public String getTipoEvento()   { return tipoEvento; }
    public LocalDate getFecha()     { return fecha; }
    public LocalTime getHora()      { return hora; }
    public ArrayList<Zona> getZonas() { return zonas; }
    public int getTotalBoletas()    { return totalBoletas; }

    public void agregarZona(Zona zona) {
        zonas.add(zona);
        totalBoletas += zona.getDisponibles();
    }

    @Override
    public String toString() {
        return "[" + tipoEvento + "] " + nombre + " — " + fecha;
    }
}
