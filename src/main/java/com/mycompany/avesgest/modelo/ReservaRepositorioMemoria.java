/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementacion en memoria del repositorio de reservas. Sirve para probar el
 * modulo sin base de datos: guarda actividades, clientes y reservas en listas
 * y usa contadores como identificadores autoincrementales.
 *
 * @author krate
 */
public class ReservaRepositorioMemoria implements ReservaRepositorio {

    private final List<Actividad> actividades = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();

    private int secuenciaActividad = 1;
    private int secuenciaCliente = 1;
    private int secuenciaReserva = 1;

    public ReservaRepositorioMemoria() {
        cargarDatosPrueba();
    }

    private void cargarDatosPrueba() {
        Actividad aves = nuevaActividad("Avistamiento de aves", "Senderismo guiado",
                "Recorrido matutino para observar aves nativas.", 45000.0, 12, true);
        Actividad cafe = nuevaActividad("Experiencia de cafe", "Tour de finca",
                "Recorrido por el cultivo y cata de cafe de origen.", 35000.0, 8, true);
        // Actividad activa pero sin configurar (no reservable)
        nuevaActividad("Caminata nocturna", "Senderismo nocturno",
                "Actividad en preparacion.", null, null, true);

        Cliente laura = nuevoCliente("1012345678", "Laura Gomez", "3001112233");
        Cliente carlos = nuevoCliente("1023456789", "Carlos Ruiz", "3104445566");

        crearReservaPrueba(aves, laura, LocalDate.now().plusDays(7), 4);
        crearReservaPrueba(cafe, carlos, LocalDate.now().plusDays(3), 2);
    }

    private Actividad nuevaActividad(String nombre, String tipo, String desc,
            Double tarifa, Integer capacidad, boolean activa) {
        Actividad a = new Actividad();
        a.setIdActividad(secuenciaActividad++);
        a.setNombre(nombre);
        a.setTipoRecorrido(tipo);
        a.setDescripcion(desc);
        a.setTarifa(tarifa);
        a.setCapacidad(capacidad);
        a.setActiva(activa);
        actividades.add(a);
        return a;
    }

    private Cliente nuevoCliente(String documento, String nombre, String telefono) {
        Cliente c = new Cliente(documento, nombre, telefono);
        c.setIdCliente(secuenciaCliente++);
        clientes.add(c);
        return c;
    }

    private void crearReservaPrueba(Actividad actividad, Cliente cliente, LocalDate fecha,
            int personas) {
        Reserva r = new Reserva();
        r.setIdReserva(secuenciaReserva++);
        r.setIdActividad(actividad.getIdActividad());
        r.setIdCliente(cliente.getIdCliente());
        r.setNombreActividad(actividad.getNombre());
        r.setNombreCliente(cliente.getNombre());
        r.setDocumentoCliente(cliente.getDocumento());
        r.setTelefonoCliente(cliente.getTelefono());
        r.setFecha(fecha);
        r.setNumeroPersonas(personas);
        r.setTarifa(actividad.getTarifa());
        r.setValorTotal(actividad.getTarifa() * personas);
        r.setFechaRegistro(LocalDateTime.now());
        r.setEstado(EstadoReserva.ACTIVA);
        reservas.add(r);
    }

    // ----------------------------------------------------------------
    @Override
    public List<Actividad> listarActividadesReservables() {
        List<Actividad> lista = new ArrayList<>();
        for (Actividad a : actividades) {
            if (a.esReservable()) {
                lista.add(a);
            }
        }
        lista.sort(Comparator.comparing(Actividad::getNombre));
        return lista;
    }

    @Override
    public Actividad buscarActividad(int idActividad) {
        for (Actividad a : actividades) {
            if (a.getIdActividad() == idActividad) {
                return a;
            }
        }
        return null;
    }

    @Override
    public Disponibilidad consultarDisponibilidad(int idActividad, LocalDate fecha) {
        return consultarDisponibilidadExcluyendo(idActividad, fecha, 0);
    }

    @Override
    public Disponibilidad consultarDisponibilidadExcluyendo(int idActividad, LocalDate fecha,
            int idReservaExcluir) {
        Actividad actividad = buscarActividad(idActividad);
        if (actividad == null || actividad.getCapacidad() == null) {
            return null;
        }
        int reservadas = 0;
        for (Reserva r : reservas) {
            if (r.getIdActividad() == idActividad && r.estaActiva()
                    && fecha.equals(r.getFecha()) && r.getIdReserva() != idReservaExcluir) {
                reservadas += r.getNumeroPersonas();
            }
        }
        return new Disponibilidad(actividad.getCapacidad(), reservadas);
    }

    @Override
    public boolean existeReservaDuplicada(String documentoCliente, int idActividad,
            LocalDate fecha) {
        for (Reserva r : reservas) {
            if (r.estaActiva() && r.getIdActividad() == idActividad
                    && fecha.equals(r.getFecha())
                    && documentoCliente != null
                    && documentoCliente.equals(r.getDocumentoCliente())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean guardarReserva(Reserva reserva, Cliente cliente) {
        if (reserva == null || cliente == null) {
            return false;
        }
        Disponibilidad disp = consultarDisponibilidad(reserva.getIdActividad(), reserva.getFecha());
        if (disp == null || reserva.getNumeroPersonas() > disp.getCuposLibres()) {
            return false;
        }

        Cliente guardado = obtenerOCrearCliente(cliente);
        reserva.setIdReserva(secuenciaReserva++);
        reserva.setIdCliente(guardado.getIdCliente());
        reserva.setNombreCliente(guardado.getNombre());
        reserva.setDocumentoCliente(guardado.getDocumento());
        reserva.setTelefonoCliente(guardado.getTelefono());
        Actividad actividad = buscarActividad(reserva.getIdActividad());
        if (actividad != null) {
            reserva.setNombreActividad(actividad.getNombre());
        }
        reserva.setFechaRegistro(LocalDateTime.now());
        reserva.setEstado(EstadoReserva.ACTIVA);
        reservas.add(reserva);
        return true;
    }

    @Override
    public boolean actualizarReserva(Reserva reserva, Cliente cliente) {
        if (reserva == null || cliente == null) {
            return false;
        }
        Reserva actual = buscarReservaInterna(reserva.getIdReserva());
        if (actual == null || !actual.estaActiva()) {
            return false;
        }
        Disponibilidad disp = consultarDisponibilidadExcluyendo(reserva.getIdActividad(),
                reserva.getFecha(), reserva.getIdReserva());
        if (disp == null || reserva.getNumeroPersonas() > disp.getCuposLibres()) {
            return false;
        }

        Cliente guardado = obtenerOCrearCliente(cliente);
        actual.setFecha(reserva.getFecha());
        actual.setNumeroPersonas(reserva.getNumeroPersonas());
        actual.setValorTotal(reserva.getValorTotal());
        actual.setIdCliente(guardado.getIdCliente());
        actual.setNombreCliente(guardado.getNombre());
        actual.setDocumentoCliente(guardado.getDocumento());
        actual.setTelefonoCliente(guardado.getTelefono());
        return true;
    }

    @Override
    public boolean cancelarReserva(int idReserva, String motivo, String credencialUsuario) {
        if (idReserva <= 0 || motivo == null || motivo.trim().isEmpty()) {
            return false;
        }
        Reserva actual = buscarReservaInterna(idReserva);
        if (actual == null || !actual.estaActiva()) {
            return false;
        }
        actual.setEstado(EstadoReserva.CANCELADA);
        actual.setMotivoCancelacion(motivo.trim());
        return true;
    }

    @Override
    public List<Reserva> listarReservasActivas() {
        return filtrarReservasActivas(null, null, null);
    }

    @Override
    public List<Reserva> filtrarReservasActivas(LocalDate desde, LocalDate hasta,
            Integer idActividad) {
        List<Reserva> lista = new ArrayList<>();
        for (Reserva r : reservas) {
            if (!r.estaActiva()) {
                continue;
            }
            if (desde != null && r.getFecha().isBefore(desde)) {
                continue;
            }
            if (hasta != null && r.getFecha().isAfter(hasta)) {
                continue;
            }
            if (idActividad != null && idActividad > 0 && r.getIdActividad() != idActividad) {
                continue;
            }
            lista.add(copiar(r));
        }
        lista.sort(Comparator.comparing(Reserva::getFecha)
                .thenComparingInt(Reserva::getIdReserva));
        return lista;
    }

    @Override
    public Reserva buscarReserva(int idReserva) {
        Reserva r = buscarReservaInterna(idReserva);
        return r == null ? null : copiar(r);
    }

    // ----------------------------------------------------------------
    private Reserva buscarReservaInterna(int idReserva) {
        for (Reserva r : reservas) {
            if (r.getIdReserva() == idReserva) {
                return r;
            }
        }
        return null;
    }

    private Cliente obtenerOCrearCliente(Cliente datos) {
        for (Cliente c : clientes) {
            if (c.getDocumento() != null && c.getDocumento().equals(datos.getDocumento())) {
                c.setNombre(datos.getNombre());
                c.setTelefono(datos.getTelefono());
                return c;
            }
        }
        Cliente nuevo = new Cliente(datos.getDocumento(), datos.getNombre(), datos.getTelefono());
        nuevo.setIdCliente(secuenciaCliente++);
        clientes.add(nuevo);
        return nuevo;
    }

    private Reserva copiar(Reserva o) {
        Reserva r = new Reserva();
        r.setIdReserva(o.getIdReserva());
        r.setIdActividad(o.getIdActividad());
        r.setIdCliente(o.getIdCliente());
        r.setNombreActividad(o.getNombreActividad());
        r.setNombreCliente(o.getNombreCliente());
        r.setDocumentoCliente(o.getDocumentoCliente());
        r.setTelefonoCliente(o.getTelefonoCliente());
        r.setUsuario(o.getUsuario());
        r.setFecha(o.getFecha());
        r.setNumeroPersonas(o.getNumeroPersonas());
        r.setTarifa(o.getTarifa());
        r.setValorTotal(o.getValorTotal());
        r.setFechaRegistro(o.getFechaRegistro());
        r.setEstado(o.getEstado());
        r.setMotivoCancelacion(o.getMotivoCancelacion());
        return r;
    }
}
