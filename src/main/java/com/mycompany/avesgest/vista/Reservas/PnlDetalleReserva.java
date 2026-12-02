/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.avesgest.vista.Reservas;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Detalle de una reserva en modo solo lectura (ventana_detalle_reserva).
 * Muestra la informacion completa de la reserva y, si esta activa, permite
 * pasar a su cancelacion. Si fue cancelada, muestra el motivo.
 *
 * @author krate
 */
public class PnlDetalleReserva extends javax.swing.JPanel {

    public PnlDetalleReserva() {
        initComponents();
    }

    public JLabel getLblTitulo() {
        return lblTitulo;
    }

    public JLabel getLblActividadValor() {
        return lblActividadValor;
    }

    public JLabel getLblFechaValor() {
        return lblFechaValor;
    }

    public JLabel getLblClienteValor() {
        return lblClienteValor;
    }

    public JLabel getLblDocumentoValor() {
        return lblDocumentoValor;
    }

    public JLabel getLblTelefonoValor() {
        return lblTelefonoValor;
    }

    public JLabel getLblPersonasValor() {
        return lblPersonasValor;
    }

    public JLabel getLblTotalValor() {
        return lblTotalValor;
    }

    public JLabel getLblEstadoValor() {
        return lblEstadoValor;
    }

    public JLabel getLblMotivo() {
        return lblMotivo;
    }

    public JScrollPane getScrollMotivo() {
        return scrollMotivo;
    }

    public JTextArea getAreaMotivo() {
        return areaMotivo;
    }

    public JButton getBtnCancelarReserva() {
        return btnCancelarReserva;
    }

    public JButton getBtnVolver() {
        return btnVolver;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblActividad = new javax.swing.JLabel();
        lblActividadValor = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        lblFechaValor = new javax.swing.JLabel();
        lblCliente = new javax.swing.JLabel();
        lblClienteValor = new javax.swing.JLabel();
        lblDocumento = new javax.swing.JLabel();
        lblDocumentoValor = new javax.swing.JLabel();
        lblTelefono = new javax.swing.JLabel();
        lblTelefonoValor = new javax.swing.JLabel();
        lblPersonas = new javax.swing.JLabel();
        lblPersonasValor = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblTotalValor = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        lblEstadoValor = new javax.swing.JLabel();
        lblMotivo = new javax.swing.JLabel();
        scrollMotivo = new javax.swing.JScrollPane();
        areaMotivo = new javax.swing.JTextArea();
        btnCancelarReserva = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        lblTitulo.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        lblTitulo.setText("Detalle de la reserva");

        lblActividad.setText("Actividad:");
        lblActividadValor.setText("-");
        lblFecha.setText("Fecha:");
        lblFechaValor.setText("-");
        lblCliente.setText("Cliente:");
        lblClienteValor.setText("-");
        lblDocumento.setText("Documento:");
        lblDocumentoValor.setText("-");
        lblTelefono.setText("Telefono:");
        lblTelefonoValor.setText("-");
        lblPersonas.setText("Personas:");
        lblPersonasValor.setText("-");
        lblTotal.setText("Valor total:");
        lblTotalValor.setText("-");
        lblEstado.setText("Estado:");
        lblEstadoValor.setText("-");
        lblMotivo.setText("Motivo de cancelacion:");

        areaMotivo.setColumns(20);
        areaMotivo.setLineWrap(true);
        areaMotivo.setRows(3);
        areaMotivo.setWrapStyleWord(true);
        areaMotivo.setEditable(false);
        scrollMotivo.setViewportView(areaMotivo);

        btnCancelarReserva.setText("Cancelar reserva");
        btnVolver.setText("Volver");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblActividad, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPersonas, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblActividadValor)
                            .addComponent(lblFechaValor)
                            .addComponent(lblClienteValor)
                            .addComponent(lblDocumentoValor)
                            .addComponent(lblTelefonoValor)
                            .addComponent(lblPersonasValor)
                            .addComponent(lblTotalValor)
                            .addComponent(lblEstadoValor)))
                    .addComponent(lblMotivo)
                    .addComponent(scrollMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCancelarReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTitulo)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblActividad).addComponent(lblActividadValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFecha).addComponent(lblFechaValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCliente).addComponent(lblClienteValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDocumento).addComponent(lblDocumentoValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTelefono).addComponent(lblTelefonoValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPersonas).addComponent(lblPersonasValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotal).addComponent(lblTotalValor))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEstado).addComponent(lblEstadoValor))
                .addGap(15, 15, 15)
                .addComponent(lblMotivo)
                .addGap(5, 5, 5)
                .addComponent(scrollMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancelarReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea areaMotivo;
    private javax.swing.JButton btnCancelarReserva;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel lblActividad;
    private javax.swing.JLabel lblActividadValor;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblClienteValor;
    private javax.swing.JLabel lblDocumento;
    private javax.swing.JLabel lblDocumentoValor;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblEstadoValor;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblFechaValor;
    private javax.swing.JLabel lblMotivo;
    private javax.swing.JLabel lblPersonas;
    private javax.swing.JLabel lblPersonasValor;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTelefonoValor;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalValor;
    private javax.swing.JScrollPane scrollMotivo;
    // End of variables declaration//GEN-END:variables
}
