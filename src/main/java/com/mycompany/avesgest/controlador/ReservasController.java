/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.controlador;

import com.mycompany.avesgest.modelo.Actividad;
import com.mycompany.avesgest.modelo.CancelacionReserva;
import com.mycompany.avesgest.modelo.ConsultaReservas;
import com.mycompany.avesgest.modelo.Disponibilidad;
import com.mycompany.avesgest.modelo.ModificacionReserva;
import com.mycompany.avesgest.modelo.RegistroReserva;
import com.mycompany.avesgest.modelo.Reserva;
import com.mycompany.avesgest.modelo.ReservaRepositorio;
import com.mycompany.avesgest.modelo.ReservaRepositorioSQL;
import com.mycompany.avesgest.vista.Reservas.FormReservas;
import com.mycompany.avesgest.vista.Reservas.PnlCancelacionReserva;
import com.mycompany.avesgest.vista.Reservas.PnlDetalleReserva;
import com.mycompany.avesgest.vista.Reservas.PnlEdicionReserva;
import com.mycompany.avesgest.vista.Reservas.PnlListaReservas;
import com.mycompany.avesgest.vista.Reservas.PnlMenuReservas;
import com.mycompany.avesgest.vista.Reservas.PnlRegistroReserva;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Controlador del modulo de gestion de reservas ecoturisticas (Modulo 4).
 *
 * Coordina las cinco operaciones del modulo (crear reserva, consultar reservas
 * activas, consultar disponibilidad, modificar y cancelar) uniendo el modelo
 * con las vistas, igual que los demas controladores del proyecto. Comparte un
 * unico ReservaRepositorio entre todas las operaciones para que los cupos se
 * mantengan consistentes mientras la ventana esta abierta.
 *
 * Las reservas pueden ser gestionadas por administrador y operario, segun la
 * historia epica HE-04.
 *
 * @author krate
 */
public class ReservasController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReservaRepositorio rep;
    private final String rolUsuario;
    private final String usuarioActivo;

    private final FormReservas vista;
    private final PnlMenuReservas pnlMenu;

    public ReservasController() {
        this("admin", "Administrador");
    }

    /**
     * @param usuarioActivo credencial del usuario con la sesion activa
     * @param rolUsuario    rol del usuario: "Administrador" u otro (operario)
     */
    public ReservasController(String usuarioActivo, String rolUsuario) {
        this.rep = new ReservaRepositorioSQL();
        this.usuarioActivo = usuarioActivo;
        this.rolUsuario = rolUsuario;
        this.vista = new FormReservas();
        this.pnlMenu = new PnlMenuReservas();
        iniciar();
    }

    private void iniciar() {
        vista.setVisible(true);
        mostrarMenu();

        pnlMenu.getBtnRegistro().addActionListener(e -> abrirRegistro());
        pnlMenu.getBtnConsultar().addActionListener(e -> abrirConsulta());
        pnlMenu.getBtnModificar().addActionListener(e -> abrirListaParaModificar());
        pnlMenu.getBtnCancelar().addActionListener(e -> abrirListaParaCancelar());
        pnlMenu.getBtnVolver().addActionListener(e -> vista.dispose());
    }

    private void mostrarPanel(JPanel panel) {
        JPanel contenido = vista.getPanelContenido();
        contenido.removeAll();
        contenido.add(panel);
        contenido.revalidate();
        contenido.repaint();
    }

    private void mostrarMenu() {
        mostrarPanel(pnlMenu);
    }

    // ================================================================
    // HU-401 / HU-405: creacion de reserva con consulta de disponibilidad
    // ================================================================
    private void abrirRegistro() {
        RegistroReserva modelo = new RegistroReserva(rep);
        modelo.setUsuario(usuarioActivo);

        List<Actividad> actividades = modelo.listarActividadesReservables();
        if (actividades.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "No hay actividades activas con tarifa y capacidad configuradas");
            return;
        }

        PnlRegistroReserva pnl = new PnlRegistroReserva();
        cargarActividades(pnl.getCmbActividad(), actividades, false);
        refrescarTarifa(pnl, actividades);

        pnl.getCmbActividad().addActionListener(e -> {
            refrescarTarifa(pnl, actividades);
            limpiarDisponibilidadRegistro(pnl);
        });
        pnl.getBtnConsultar().addActionListener(e ->
                consultarDisponibilidadRegistro(pnl, actividades, modelo));
        pnl.getBtnFinalizar().addActionListener(e ->
                finalizarRegistro(pnl, actividades, modelo));
        pnl.getBtnCancelar().addActionListener(e -> cancelarRegistro());

        mostrarPanel(pnl);
    }

    private void refrescarTarifa(PnlRegistroReserva pnl, List<Actividad> actividades) {
        Actividad actividad = actividadSeleccionada(pnl.getCmbActividad(), actividades);
        pnl.getLblTarifaValor().setText(actividad == null || actividad.getTarifa() == null
                ? "-" : "$" + actividad.getTarifa());
        recalcularTotalRegistro(pnl, actividades);
    }

    private void consultarDisponibilidadRegistro(PnlRegistroReserva pnl,
            List<Actividad> actividades, RegistroReserva modelo) {
        Actividad actividad = actividadSeleccionada(pnl.getCmbActividad(), actividades);
        LocalDate fecha = pnl.getFecha();
        Disponibilidad disp = modelo.consultarDisponibilidad(actividad, fecha);
        if (disp == null) {
            limpiarDisponibilidadRegistro(pnl);
            return;
        }
        pnl.getLblCapacidadValor().setText(String.valueOf(disp.getCapacidad()));
        pnl.getLblReservadasValor().setText(String.valueOf(disp.getPersonasReservadas()));
        pnl.getLblCuposValor().setText(String.valueOf(disp.getCuposLibres()));
        pnl.getLblEstadoValor().setText(disp.getEstado());
    }

    private void limpiarDisponibilidadRegistro(PnlRegistroReserva pnl) {
        pnl.getLblCapacidadValor().setText("-");
        pnl.getLblReservadasValor().setText("-");
        pnl.getLblCuposValor().setText("-");
        pnl.getLblEstadoValor().setText("-");
    }

    private void recalcularTotalRegistro(PnlRegistroReserva pnl, List<Actividad> actividades) {
        Actividad actividad = actividadSeleccionada(pnl.getCmbActividad(), actividades);
        Integer personas = parseEnteroSilencioso(pnl.getTxtPersonas().getText());
        if (actividad == null || actividad.getTarifa() == null || personas == null
                || personas <= 0) {
            pnl.getLblTotalValor().setText("-");
            return;
        }
        pnl.getLblTotalValor().setText("$" + (actividad.getTarifa() * personas));
    }

    private void finalizarRegistro(PnlRegistroReserva pnl, List<Actividad> actividades,
            RegistroReserva modelo) {
        Actividad actividad = actividadSeleccionada(pnl.getCmbActividad(), actividades);
        LocalDate fecha = pnl.getFecha();
        Integer personas = parseEntero(pnl.getTxtPersonas().getText(), "numero de personas");
        if (personas == null) {
            return;
        }
        String nombre = pnl.getTxtNombre().getText();
        String documento = pnl.getTxtDocumento().getText();
        String telefono = pnl.getTxtTelefono().getText();

        // Mostrar la tarifa y los cupos antes de validar (refuerzo visual)
        recalcularTotalRegistro(pnl, actividades);

        if (!modelo.validarDatos(actividad, fecha, nombre, documento, telefono, personas)) {
            return;
        }

        if (!confirmar(modelo.generarResumen(actividad, fecha, nombre, personas))) {
            return;
        }

        if (modelo.confirmar(actividad, fecha, nombre, documento, telefono, personas)) {
            mostrarMenu();
        }
    }

    private void cancelarRegistro() {
        int opcion = JOptionPane.showConfirmDialog(null,
                "Desea cancelar el registro? No se guardara nada",
                "Cancelar registro", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            mostrarMenu();
        }
    }

    // ================================================================
    // HU-402: consulta de reservas activas (solo lectura)
    // ================================================================
    private void abrirConsulta() {
        ConsultaReservas modelo = new ConsultaReservas(rep);
        PnlListaReservas pnl = new PnlListaReservas();

        cargarActividadesFiltro(pnl.getCmbActividad(), modelo.listarActividadesReservables());
        llenarTablaReservas(pnl.getModeloTabla(), modelo.listarTodas());

        pnl.getBtnFiltrar().addActionListener(e -> filtrarReservas(pnl, modelo));
        pnl.getBtnLimpiar().addActionListener(e -> limpiarFiltros(pnl, modelo));
        pnl.getBtnDetalle().addActionListener(e -> verDetalleConsulta(pnl, modelo));
        pnl.getBtnModificar().addActionListener(e -> {
            Integer idReserva = idReservaDe(pnl.getTablaReservas());
            if (idReserva == null) {
                JOptionPane.showMessageDialog(null, "Seleccione una reserva de la lista");
                return;
            }
            abrirEdicion(idReserva);
        });
        pnl.getBtnVolver().addActionListener(e -> mostrarMenu());

        mostrarPanel(pnl);
    }

    private void filtrarReservas(PnlListaReservas pnl, ConsultaReservas modelo) {
        // Las fechas solo filtran si la casilla esta marcada; si no, quedan null
        LocalDate desde = pnl.getDesde();
        LocalDate hasta = pnl.getHasta();
        Integer idActividad = idActividadDe(pnl.getCmbActividad());

        List<Reserva> resultado = modelo.consultar(desde, hasta, idActividad);
        if (resultado == null) {
            return;
        }
        llenarTablaReservas(pnl.getModeloTabla(), resultado);
        if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "No hay reservas que cumplan el filtro. Puede cambiar los criterios");
        }
    }

    private void limpiarFiltros(PnlListaReservas pnl, ConsultaReservas modelo) {
        pnl.getChkFecha().setSelected(false);
        pnl.getSpnDesde().setEnabled(false);
        pnl.getSpnHasta().setEnabled(false);
        pnl.getCmbActividad().setSelectedIndex(0);
        llenarTablaReservas(pnl.getModeloTabla(), modelo.listarTodas());
    }

    private void verDetalleConsulta(PnlListaReservas pnl, ConsultaReservas modelo) {
        Integer idReserva = idReservaDe(pnl.getTablaReservas());
        if (idReserva == null) {
            JOptionPane.showMessageDialog(null, "Seleccione una reserva de la lista");
            return;
        }
        Reserva reserva = modelo.consultarDetalle(idReserva);
        mostrarDetalle(reserva, this::abrirConsulta);
    }

    // ================================================================
    // Detalle de reserva (compartido). Permite pasar a la cancelacion.
    // ================================================================
    private void mostrarDetalle(Reserva reserva, Runnable alVolver) {
        if (reserva == null) {
            JOptionPane.showMessageDialog(null, "No se encontro la reserva seleccionada");
            return;
        }

        PnlDetalleReserva pnl = new PnlDetalleReserva();
        pnl.getLblTitulo().setText("Detalle de la reserva N. " + reserva.getIdReserva());
        pnl.getLblActividadValor().setText(textoSeguro(reserva.getNombreActividad()));
        pnl.getLblFechaValor().setText(formatearFecha(reserva.getFecha()));
        pnl.getLblClienteValor().setText(textoSeguro(reserva.getNombreCliente()));
        pnl.getLblDocumentoValor().setText(textoSeguro(reserva.getDocumentoCliente()));
        pnl.getLblTelefonoValor().setText(textoSeguro(reserva.getTelefonoCliente()));
        pnl.getLblPersonasValor().setText(String.valueOf(reserva.getNumeroPersonas()));
        pnl.getLblTotalValor().setText("$" + reserva.getValorTotal());
        pnl.getLblEstadoValor().setText(reserva.getEstado().getDescripcion());

        boolean cancelada = !reserva.estaActiva();
        pnl.getLblMotivo().setVisible(cancelada);
        pnl.getScrollMotivo().setVisible(cancelada);
        pnl.getAreaMotivo().setText(cancelada
                ? textoSeguro(reserva.getMotivoCancelacion()) : "");

        // Solo se puede cancelar una reserva activa
        pnl.getBtnCancelarReserva().setEnabled(reserva.estaActiva());
        pnl.getBtnCancelarReserva().addActionListener(e ->
                abrirCancelacion(reserva.getIdReserva(), () -> mostrarDetalle(
                        new ConsultaReservas(rep).consultarDetalle(reserva.getIdReserva()),
                        alVolver)));
        pnl.getBtnVolver().addActionListener(e -> alVolver.run());

        mostrarPanel(pnl);
    }

    // ================================================================
    // HU-403: modificacion de reserva
    // ================================================================
    private void abrirListaParaModificar() {
        abrirConsulta();
    }

    private void abrirEdicion(int idReserva) {
        ModificacionReserva modelo = new ModificacionReserva(rep);
        modelo.setUsuario(usuarioActivo);

        Reserva reserva = modelo.cargarReservaModificable(idReserva);
        if (reserva == null) {
            return;
        }

        PnlEdicionReserva pnl = new PnlEdicionReserva();
        pnl.getLblActividadValor().setText(textoSeguro(reserva.getNombreActividad()));
        pnl.setFecha(reserva.getFecha());
        pnl.getTxtNombre().setText(textoSeguro(reserva.getNombreCliente()));
        pnl.getTxtDocumento().setText(textoSeguro(reserva.getDocumentoCliente()));
        pnl.getTxtTelefono().setText(textoSeguro(reserva.getTelefonoCliente()));
        pnl.getTxtPersonas().setText(String.valueOf(reserva.getNumeroPersonas()));
        pnl.getLblTotalValor().setText("$" + reserva.getValorTotal());

        pnl.getBtnConsultar().addActionListener(e -> consultarDisponibilidadEdicion(pnl, modelo));
        pnl.getBtnFinalizar().addActionListener(e -> finalizarEdicion(pnl, modelo));
        pnl.getBtnCancelar().addActionListener(e -> abrirConsulta());

        mostrarPanel(pnl);
    }

    private void consultarDisponibilidadEdicion(PnlEdicionReserva pnl,
            ModificacionReserva modelo) {
        LocalDate fecha = pnl.getFecha();
        Disponibilidad disp = modelo.consultarDisponibilidad(fecha);
        if (disp == null) {
            pnl.getLblCuposValor().setText("-");
            pnl.getLblEstadoValor().setText("-");
            return;
        }
        pnl.getLblCuposValor().setText(String.valueOf(disp.getCuposLibres()));
        pnl.getLblEstadoValor().setText(disp.getEstado());

        Integer personas = parseEnteroSilencioso(pnl.getTxtPersonas().getText());
        if (personas != null && personas > 0) {
            pnl.getLblTotalValor().setText("$" + modelo.calcularValorTotal(personas));
        }
    }

    private void finalizarEdicion(PnlEdicionReserva pnl, ModificacionReserva modelo) {
        LocalDate fecha = pnl.getFecha();
        Integer personas = parseEntero(pnl.getTxtPersonas().getText(), "numero de personas");
        if (personas == null) {
            return;
        }
        String nombre = pnl.getTxtNombre().getText();
        String documento = pnl.getTxtDocumento().getText();
        String telefono = pnl.getTxtTelefono().getText();

        if (!modelo.validarDatos(fecha, nombre, documento, telefono, personas)) {
            return;
        }

        if (!confirmar(modelo.generarResumen(fecha, nombre, personas))) {
            return;
        }

        if (modelo.confirmar(fecha, nombre, documento, telefono, personas)) {
            abrirConsulta();
        }
    }

    // ================================================================
    // HU-404: cancelacion de reserva
    // ================================================================
    private void abrirListaParaCancelar() {
        ConsultaReservas consulta = new ConsultaReservas(rep);
        PnlListaReservas pnl = new PnlListaReservas();

        cargarActividadesFiltro(pnl.getCmbActividad(), consulta.listarActividadesReservables());
        llenarTablaReservas(pnl.getModeloTabla(), consulta.listarTodas());
        pnl.getBtnModificar().setVisible(false);
        pnl.getBtnDetalle().setText("Cancelar reserva seleccionada");

        pnl.getBtnFiltrar().addActionListener(e -> filtrarReservas(pnl, consulta));
        pnl.getBtnLimpiar().addActionListener(e -> limpiarFiltros(pnl, consulta));
        pnl.getBtnDetalle().addActionListener(e -> {
            Integer idReserva = idReservaDe(pnl.getTablaReservas());
            if (idReserva == null) {
                JOptionPane.showMessageDialog(null, "Seleccione una reserva de la lista");
                return;
            }
            abrirCancelacion(idReserva, this::abrirListaParaCancelar);
        });
        pnl.getBtnVolver().addActionListener(e -> mostrarMenu());

        mostrarPanel(pnl);
    }

    private void abrirCancelacion(int idReserva, Runnable alVolver) {
        CancelacionReserva modelo = new CancelacionReserva(rep);
        modelo.setUsuario(usuarioActivo);

        Reserva reserva = modelo.obtenerDetalle(idReserva);
        if (!modelo.verificarEstado()) {
            return;
        }

        PnlCancelacionReserva pnl = new PnlCancelacionReserva();
        pnl.getLblReservaValor().setText(String.valueOf(reserva.getIdReserva()));
        pnl.getLblActividadValor().setText(textoSeguro(reserva.getNombreActividad()));
        pnl.getLblFechaValor().setText(formatearFecha(reserva.getFecha()));
        pnl.getLblClienteValor().setText(textoSeguro(reserva.getNombreCliente()));
        pnl.getLblPersonasValor().setText(String.valueOf(reserva.getNumeroPersonas()));

        pnl.getBtnCancelarReserva().addActionListener(e -> cancelarReserva(pnl, modelo, alVolver));
        pnl.getBtnVolver().addActionListener(e -> alVolver.run());

        mostrarPanel(pnl);
    }

    private void cancelarReserva(PnlCancelacionReserva pnl, CancelacionReserva modelo,
            Runnable alVolver) {
        modelo.setMotivo(pnl.getTxtMotivo().getText());
        if (!modelo.validarMotivo()) {
            return;
        }
        if (!confirmar(modelo.generarResumen())) {
            return;
        }
        if (modelo.confirmar()) {
            alVolver.run();
        }
    }

    // ================================================================
    // Utilidades comunes
    // ================================================================
    private void cargarActividades(JComboBox<String> combo, List<Actividad> actividades,
            boolean conTodas) {
        combo.removeAllItems();
        if (conTodas) {
            combo.addItem("Todas");
        }
        for (Actividad a : actividades) {
            combo.addItem(a.getNombre());
        }
    }

    private void cargarActividadesFiltro(JComboBox<String> combo, List<Actividad> actividades) {
        actividadesFiltro = new ArrayList<>(actividades);
        cargarActividades(combo, actividades, true);
    }

    private List<Actividad> actividadesFiltro = new ArrayList<>();

    private Actividad actividadSeleccionada(JComboBox<String> combo, List<Actividad> actividades) {
        int idx = combo.getSelectedIndex();
        if (idx < 0 || idx >= actividades.size()) {
            return null;
        }
        return actividades.get(idx);
    }

    private Integer idActividadDe(JComboBox<String> combo) {
        int idx = combo.getSelectedIndex();
        // El indice 0 es "Todas"
        if (idx <= 0 || idx - 1 >= actividadesFiltro.size()) {
            return null;
        }
        return actividadesFiltro.get(idx - 1).getIdActividad();
    }

    private void llenarTablaReservas(DefaultTableModel tabla, List<Reserva> reservas) {
        tabla.setRowCount(0);
        for (Reserva r : reservas) {
            tabla.addRow(new Object[]{
                r.getIdReserva(),
                r.getNombreActividad(),
                formatearFecha(r.getFecha()),
                r.getNombreCliente(),
                r.getNumeroPersonas(),
                r.getValorTotal()
            });
        }
    }

    private Integer idReservaDe(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        try {
            return Integer.valueOf(String.valueOf(tabla.getModel().getValueAt(fila, 0)));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean confirmar(String resumen) {
        int opcion = JOptionPane.showConfirmDialog(null,
                resumen + "\n\nConfirma la operacion?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        return opcion == JOptionPane.YES_OPTION;
    }

    /**
     * Lee un entero obligatorio de un campo de texto. Si no es valido, muestra
     * un error y devuelve null.
     */
    private Integer parseEntero(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Debe indicar el " + campo);
            return null;
        }
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "El " + campo + " debe ser un numero entero");
            return null;
        }
    }

    private Integer parseEnteroSilencioso(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String formatearFecha(LocalDate fecha) {
        return fecha == null ? "-" : fecha.format(FORMATO_FECHA);
    }

    private String textoSeguro(String texto) {
        return texto == null ? "-" : texto;
    }
}
