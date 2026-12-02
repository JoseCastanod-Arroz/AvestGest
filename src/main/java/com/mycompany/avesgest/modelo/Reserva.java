/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Reserva de una actividad ecoturistica (diccionario RESERVA del Modulo 4).
 *
 * Guarda la actividad, el cliente, la fecha de la actividad, el numero de
 * personas, la tarifa vigente al momento de reservar, el valor total, el
 * usuario que la registro y la fecha de registro. El estado indica si la
 * reserva esta activa o cancelada; si fue cancelada se guarda su motivo.
 *
 * @author krate
 */
public class Reserva {

    private int idReserva;
    private int idActividad;
    private int idCliente;
    private String nombreActividad;   // solo presentacion (viene del repositorio)
    private String nombreCliente;     // solo presentacion
    private String documentoCliente;  // solo presentacion
    private String telefonoCliente;   // solo presentacion
    private String usuario;           // credencial de quien la registro
    private LocalDate fecha;
    private int numeroPersonas;
    private double tarifa;            // tarifa del momento
    private double valorTotal;
    private LocalDateTime fechaRegistro;
    private EstadoReserva estado;
    private String motivoCancelacion;

    public Reserva() {
        this.estado = EstadoReserva.ACTIVA;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(int idReserva) {
        this.idReserva = idReserva;
    }

    public int getIdActividad() {
        return idActividad;
    }

    public void setIdActividad(int idActividad) {
        this.idActividad = idActividad;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreActividad() {
        return nombreActividad;
    }

    public void setNombreActividad(String nombreActividad) {
        this.nombreActividad = nombreActividad;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getDocumentoCliente() {
        return documentoCliente;
    }

    public void setDocumentoCliente(String documentoCliente) {
        this.documentoCliente = documentoCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getNumeroPersonas() {
        return numeroPersonas;
    }

    public void setNumeroPersonas(int numeroPersonas) {
        this.numeroPersonas = numeroPersonas;
    }

    public double getTarifa() {
        return tarifa;
    }

    public void setTarifa(double tarifa) {
        this.tarifa = tarifa;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado = estado;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }

    public void setMotivoCancelacion(String motivoCancelacion) {
        this.motivoCancelacion = motivoCancelacion;
    }

    /**
     * Indica si la reserva esta activa (no cancelada).
     *
     * @return true si la reserva esta vigente
     */
    public boolean estaActiva() {
        return estado == EstadoReserva.ACTIVA;
    }
}
