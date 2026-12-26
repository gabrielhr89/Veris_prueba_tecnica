package ec.prueba.reportes;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ec.prueba.reportes.bo.NegocioException;
import ec.prueba.reportes.almacen.Almacen;
import ec.prueba.reportes.bo.SolicitudBO;
import ec.prueba.reportes.cola.Cola;
import ec.prueba.reportes.dao.ConvenioDAO;
import ec.prueba.reportes.dao.SolicitudDAO;
import ec.prueba.reportes.dto.ConvenioDTO;
import ec.prueba.reportes.dto.SolicitudEntrada;
import ec.prueba.reportes.dto.SolicitudSalida;

// Pruebas de las reglas de edición y anulación. No usan la base: los DAO son simulados (mock).
class SolicitudBOTest {

    private final SolicitudDAO solicitudDAO = mock(SolicitudDAO.class);
    private final ConvenioDAO convenioDAO = mock(ConvenioDAO.class);
    private final Cola cola = mock(Cola.class);
    private final SolicitudBO bo = new SolicitudBO(solicitudDAO, convenioDAO, cola, mock(Almacen.class));

    private final SolicitudEntrada datos = new SolicitudEntrada(
            1, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), List.of("a@ejemplo.test"));

    // Hace que el DAO simulado devuelva una solicitud en el estado indicado.
    private void existeEnEstado(String estado) {
        when(solicitudDAO.buscar(1, 10L)).thenReturn(new SolicitudSalida(
                10, 1, "Convenio", datos.fechaDesde(), datos.fechaHasta(), datos.destinatarios(),
                estado, estado, null, OffsetDateTime.now(), "ana.demo"));
    }

    @Test
    void editaEnIngresada() {
        existeEnEstado("ING");
        when(convenioDAO.listar(1)).thenReturn(List.of(new ConvenioDTO(1, "Convenio")));
        when(solicitudDAO.editar(1, 10L, "ING", "ana.demo", datos)).thenReturn(1);

        bo.editar(1, "ana.demo", 10L, datos);

        verify(solicitudDAO).editar(1, 10L, "ING", "ana.demo", datos);
    }

    @Test
    void noEditaEnGenerada() {
        existeEnEstado("GEN");

        assertThrows(NegocioException.class, () -> bo.editar(1, "ana.demo", 10L, datos));

        verify(solicitudDAO, never()).editar(1, 10L, "GEN", "ana.demo", datos);
    }

    @Test
    void anulaEnIngresada() {
        existeEnEstado("ING");
        when(solicitudDAO.anular(1, 10L, "ING", "ana.demo", "duplicada")).thenReturn(1);

        bo.anular(1, "ana.demo", 10L, "duplicada");

        verify(solicitudDAO).insertarHistorial(10L, "ING", "ANU", "ana.demo", "duplicada");
    }

    @Test
    void noAnulaDosVeces() {
        existeEnEstado("ANU");

        assertThrows(NegocioException.class, () -> bo.anular(1, "ana.demo", 10L, "otra vez"));
    }

    @Test
    void generarDejaLaSolicitudEnLaCola() {
        existeEnEstado("ING");

        bo.generar(1, "ana.demo", 10L);

        verify(cola).enviar(10L);
    }

    @Test
    void noGeneraUnaAnulada() {
        existeEnEstado("ANU");

        assertThrows(NegocioException.class, () -> bo.generar(1, "ana.demo", 10L));

        verify(cola, never()).enviar(10L);
    }

    @Test
    void otraEmpresaNoEncuentraLaSolicitud() {
        existeEnEstado("ING");

        assertThrows(NegocioException.class, () -> bo.anular(2, "luis.demo", 10L, "no es mía"));
    }
}
