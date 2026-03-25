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
    private String comprobante;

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
        this.comprobante  = "";
    }

    public String getCedula()              { return cedula; }
    public String getComprador()           { return comprador; }
    public Evento getEvento()              { return evento; }
    public Zona   getZona()                { return zona; }
    public int    getCantidad()            { return cantidad; }
    public double getTotal()               { return total; }
    public String getEstado()              { return estado; }
    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public String getMetodoPago()          { return metodoPago; }
    public String getComprobante()         { return comprobante; }

    public void pagar(String comprobante) {
        this.estado      = "PAGADA";
        this.comprobante = comprobante;
    }

    public void cancelar() {
        this.estado = "CANCELADA";
    }

    /** Libera las boletas de vuelta a la zona y marca la compra como EXPIRADA */
    public void expirar() {
        if ("RESERVADA".equals(estado)) {
            zona.liberar(cantidad);
            estado = "EXPIRADA";
        }
    }

    /** true si la reserva ya superó el tiempo máximo sin pago */
    public boolean estaExpirada(long horasLimite) {
        return "RESERVADA".equals(estado) &&
                fechaReserva.plusHours(horasLimite).isBefore(LocalDateTime.now());
    }
}
