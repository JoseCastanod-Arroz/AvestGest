/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.avesgest.vista.Reservas;

import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Listado de reservas activas (lista_reservas, HU-402). Permite filtrar por un
 * rango de fechas (con selectores de fecha, activables con una casilla) y por
 * actividad, limpiar los filtros, y seleccionar una reserva para ver su detalle
 * o modificarla.
 *
 * @author krate
 */
public class PnlListaReservas extends javax.swing.JPanel {

    public PnlListaReservas() {
        initComponents();
        // Las fechas solo se aplican si la casilla esta marcada
        chkFecha.addActionListener(e -> actualizarEstadoFechas());
        actualizarEstadoFechas();
    }

    private void actualizarEstadoFechas() {
        boolean activo = chkFecha.isSelected();
        spnDesde.setEnabled(activo);
        spnHasta.setEnabled(activo);
    }

    public JCheckBox getChkFecha() {
        return chkFecha;
    }

    public JSpinner getSpnDesde() {
        return spnDesde;
    }

    public JSpinner getSpnHasta() {
        return spnHasta;
    }

    /**
     * @return true si el usuario activo el filtro por fechas
     */
    public boolean isFiltrarPorFecha() {
        return chkFecha.isSelected();
    }

    /**
     * @return la fecha inicial del filtro, o null si el filtro esta desactivado
     */
    public LocalDate getDesde() {
        return chkFecha.isSelected() ? UtilFecha.leerFecha(spnDesde) : null;
    }

    /**
     * @return la fecha final del filtro, o null si el filtro esta desactivado
     */
    public LocalDate getHasta() {
        return chkFecha.isSelected() ? UtilFecha.leerFecha(spnHasta) : null;
    }

    public JComboBox<String> getCmbActividad() {
        return cmbActividad;
    }

    public JButton getBtnFiltrar() {
        return btnFiltrar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JButton getBtnDetalle() {
        return btnDetalle;
    }

    public JButton getBtnModificar() {
        return btnModificar;
    }

    public JButton getBtnVolver() {
        return btnVolver;
    }

    public JTable getTablaReservas() {
        return tablaReservas;
    }

    public DefaultTableModel getModeloTabla() {
        return (DefaultTableModel) tablaReservas.getModel();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        chkFecha = new javax.swing.JCheckBox();
        lblDesde = new javax.swing.JLabel();
        spnDesde = UtilFecha.crearSpinnerFecha();
        lblHasta = new javax.swing.JLabel();
        spnHasta = UtilFecha.crearSpinnerFecha();
        lblActividad = new javax.swing.JLabel();
        cmbActividad = new javax.swing.JComboBox<>();
        btnFiltrar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        scrollTabla = new javax.swing.JScrollPane();
        tablaReservas = new javax.swing.JTable();
        btnDetalle = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        chkFecha.setText("Filtrar por fechas");
        lblDesde.setText("Desde:");
        lblHasta.setText("Hasta:");
        lblActividad.setText("Actividad:");

        btnFiltrar.setText("Filtrar");
        btnLimpiar.setText("Limpiar filtros");

        tablaReservas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"Reserva", "Actividad", "Fecha", "Cliente", "Personas", "Valor total"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        scrollTabla.setViewportView(tablaReservas);

        btnDetalle.setText("Ver detalle");
        btnModificar.setText("Modificar reserva");
        btnVolver.setText("Volver");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(chkFecha)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblDesde)
                .addGap(8, 8, 8)
                .addComponent(spnDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(lblHasta)
                .addGap(8, 8, 8)
                .addComponent(spnHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblActividad)
                .addGap(8, 8, 8)
                .addComponent(cmbActividad, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnFiltrar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(scrollTabla)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(btnDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(chkFecha)
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDesde)
                    .addComponent(spnDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHasta)
                    .addComponent(spnHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblActividad)
                    .addComponent(cmbActividad, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFiltrar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addComponent(scrollTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDetalle;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JCheckBox chkFecha;
    private javax.swing.JComboBox<String> cmbActividad;
    private javax.swing.JLabel lblActividad;
    private javax.swing.JLabel lblDesde;
    private javax.swing.JLabel lblHasta;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JSpinner spnDesde;
    private javax.swing.JSpinner spnHasta;
    private javax.swing.JTable tablaReservas;
    // End of variables declaration//GEN-END:variables
}
