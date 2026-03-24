package modelo;

import java.time.LocalDateTime;

public class Compra {

    private String cedula;
    private String comprador;
    private Evento evento;
    private Zona zona;
    private int cantidad;
    private double total;
    private String estado;
    private LocalDateTime fechaReserva;
    private String metodoPago;

    public Compra(String cedula, String comprador,
                  Evento evento, Zona zona, int cantidad, String metodoPago) {

        this.cedula       = cedula;
        this.comprador    = comprador;
        this.evento       = evento;
        this.zona         = zona;
        this.cantidad     = cantidad;
        this.total        = cantidad * zona.getPrecio();
        this.estado       = "RESERVADA";
        this.fechaReserva = LocalDateTime.now();
        this.metodoPago   = metodoPago;
    }

    public String getCedula()           { return cedula; }
    public String getComprador()        { return comprador; }
    public Evento getEvento()           { return evento; }
    public Zona getZona()               { return zona; }
    public int getCantidad()            { return cantidad; }
    public double getTotal()            { return total; }
    public String getEstado()           { return estado; }
    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public String getMetodoPago()       { return metodoPago; }

    public void pagar()    { estado = "PAGADA"; }
    public void cancelar() { estado = "CANCELADA"; }
}