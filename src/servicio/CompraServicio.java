package servicio;

import modelo.Compra;
import persistencia.BaseDatos;
import util.Configuracion;

import java.util.List;

public class CompraServicio {

    /**
     * Recorre todas las compras RESERVADAS y libera las que superaron el tiempo límite.
     * Debe llamarse periódicamente (ej. al abrir VentanaReportarPago o con un Timer).
     */
    public void liberarReservasExpiradas() {
        long horas = Configuracion.horasReserva();
        for (Compra c : BaseDatos.compras) {
            if (c.estaExpirada(horas)) {
                c.expirar();
            }
        }
    }

    /**
     * Busca todas las compras RESERVADAS de una cédula.
     */
    public List<Compra> buscarReservasPendientes(String cedula) {
        List<Compra> result = new java.util.ArrayList<>();
        for (Compra c : BaseDatos.compras) {
            if (c.getCedula().equals(cedula) && "RESERVADA".equals(c.getEstado())) {
                result.add(c);
            }
        }
        return result;
    }
}
