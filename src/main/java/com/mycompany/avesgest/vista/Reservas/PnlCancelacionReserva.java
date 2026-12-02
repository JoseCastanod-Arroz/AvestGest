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
 * Formulario de cancelacion de reserva (ventana_cancelacion_reserva, HU-404).
 * Muestra el detalle de la reserva seleccionada y pide un motivo (de 10 a 250
 * caracteres) antes de cancelar. La confirmacion la pide el controlador.
 *
 * @author krate
 */
public class PnlCancelacionReserva extends javax.swing.JPanel {

    public PnlCancelacionReserva() {
        initComponents();
    }

    public JLabel getLblReservaValor() {
        return lblReservaValor;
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

    public JLabel getLblPersonasValor() {
        return lblPersonasValor;
    }

    public JTextArea getTxtMotivo() {
        return txtMotivo;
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
        lblReserva = new javax.swing.JLabel();
        lblReservaValor = new javax.swing.JLabel();
        lblActividad = new javax.swing.JLabel();
        lblActividadValor = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        lblFechaValor = new javax.swing.JLabel();
        lblCliente = new javax.swing.JLabel();
        lblClienteValor = new javax.swing.JLabel();
        lblPersonas = new javax.swing.JLabel();
        lblPersonasValor = new javax.swing.JLabel();
        lblMotivo = new javax.swing.JLabel();
        scrollMotivo = new javax.swing.JScrollPane();
        txtMotivo = new javax.swing.JTextArea();
        btnCancelarReserva = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        lblTitulo.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        lblTitulo.setText("Cancelacion de reserva");

        lblReserva.setText("Reserva N.:");
        lblReservaValor.setText("-");
        lblActividad.setText("Actividad:");
        lblActividadValor.setText("-");
        lblFecha.setText("Fecha:");
        lblFechaValor.setText("-");
        lblCliente.setText("Cliente:");
        lblClienteValor.setText("-");
        lblPersonas.setText("Personas:");
        lblPersonasValor.setText("-");
        lblMotivo.setText("Motivo de la cancelacion (10 a 250 caracteres):");

        txtMotivo.setColumns(20);
        txtMotivo.setLineWrap(true);
        txtMotivo.setRows(4);
        txtMotivo.setWrapStyleWord(true);
        scrollMotivo.setViewportView(txtMotivo);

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
                            .addComponent(lblReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblActividad, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPersonas, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblReservaValor)
                            .addComponent(lblActividadValor)
                            .addComponent(lblFechaValor)
                            .addComponent(lblClienteValor)
                            .addComponent(lblPersonasValor)))
                    .addComponent(lblMotivo)
                    .addComponent(scrollMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCancelarReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(lblReserva).addComponent(lblReservaValor))
                .addGap(8, 8, 8)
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
                    .addComponent(lblPersonas).addComponent(lblPersonasValor))
                .addGap(18, 18, 18)
                .addComponent(lblMotivo)
                .addGap(5, 5, 5)
                .addComponent(scrollMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancelarReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelarReserva;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel lblActividad;
    private javax.swing.JLabel lblActividadValor;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblClienteValor;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblFechaValor;
    private javax.swing.JLabel lblMotivo;
    private javax.swing.JLabel lblPersonas;
    private javax.swing.JLabel lblPersonasValor;
    private javax.swing.JLabel lblReserva;
    private javax.swing.JLabel lblReservaValor;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JScrollPane scrollMotivo;
    private javax.swing.JTextArea txtMotivo;
    // End of variables declaration//GEN-END:variables
}
