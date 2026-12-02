/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.modelo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion del repositorio de reservas contra PostgreSQL.
 *
 * Las operaciones que afectan cupos (crear, modificar y cancelar) se hacen
 * dentro de una transaccion que bloquea las reservas de la actividad y la
 * fecha (SELECT ... FOR UPDATE) para que dos reservas simultaneas no superen
 * la capacidad. Las consultas son de solo lectura.
 *
 * @author krate
 */
public class ReservaRepositorioSQL implements ReservaRepositorio {

    // Columnas comunes de una reserva con los datos de actividad, cliente,
    // usuario, estado y el motivo de cancelacion si existe.
    private static final String COLUMNAS =
            "r.id_reserva, r.id_actividad, r.id_cliente, a.nombre AS actividad, "
            + "c.nombre AS cliente, c.documento, c.telefono, u.usuario, "
            + "r.fecha, r.numero_personas, r.tarifa, r.valor_total, r.fecha_registro, "
            + "er.nombre AS estado, cr.motivo";

    private static final String DESDE_RESERVA =
            "FROM reserva r "
            + "JOIN actividad a ON a.id_actividad = r.id_actividad "
            + "JOIN cliente c ON c.id_cliente = r.id_cliente "
            + "JOIN estado_reserva er ON er.id_estado_reserva = r.id_estado_reserva "
            + "LEFT JOIN usuario u ON u.id_usuario = r.id_usuario "
            + "LEFT JOIN cancelacion_reserva cr ON cr.id_reserva = r.id_reserva ";

    // ----------------------------------------------------------------
    // Catalogo de actividades
    // ----------------------------------------------------------------
    @Override
    public List<Actividad> listarActividadesReservables() {
        List<Actividad> lista = new ArrayList<>();
        String sql = "SELECT id_actividad, nombre, tipo_recorrido, descripcion, "
                + "tarifa, capacidad, activa FROM actividad "
                + "WHERE activa = TRUE AND tarifa IS NOT NULL AND tarifa > 0 "
                + "AND capacidad IS NOT NULL AND capacidad > 0 "
                + "ORDER BY nombre";
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearActividad(rs));
            }
        } catch (SQLException ex) {
            reportar("listar actividades reservables", ex);
        }
        return lista;
    }

    @Override
    public Actividad buscarActividad(int idActividad) {
        String sql = "SELECT id_actividad, nombre, tipo_recorrido, descripcion, "
                + "tarifa, capacidad, activa FROM actividad WHERE id_actividad = ?";
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearActividad(rs) : null;
            }
        } catch (SQLException ex) {
            reportar("buscar la actividad", ex);
            return null;
        }
    }

    // ----------------------------------------------------------------
    // Disponibilidad
    // ----------------------------------------------------------------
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
        int reservadas = contarPersonasReservadas(idActividad, fecha, idReservaExcluir);
        return new Disponibilidad(actividad.getCapacidad(), reservadas);
    }

    private int contarPersonasReservadas(int idActividad, LocalDate fecha, int idReservaExcluir) {
        String sql = "SELECT COALESCE(SUM(numero_personas), 0) FROM reserva "
                + "WHERE id_actividad = ? AND fecha = ? AND id_estado_reserva = ? "
                + "AND id_reserva <> ?";
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setInt(3, EstadoReserva.ACTIVA.getId());
            ps.setInt(4, idReservaExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            reportar("consultar personas reservadas", ex);
            return 0;
        }
    }

    @Override
    public boolean existeReservaDuplicada(String documentoCliente, int idActividad,
            LocalDate fecha) {
        String sql = "SELECT 1 FROM reserva r "
                + "JOIN cliente c ON c.id_cliente = r.id_cliente "
                + "WHERE c.documento = ? AND r.id_actividad = ? AND r.fecha = ? "
                + "AND r.id_estado_reserva = ?";
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, documentoCliente);
            ps.setInt(2, idActividad);
            ps.setDate(3, Date.valueOf(fecha));
            ps.setInt(4, EstadoReserva.ACTIVA.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            reportar("verificar reserva duplicada", ex);
            return false;
        }
    }

    // ----------------------------------------------------------------
    // Creacion de reserva
    // ----------------------------------------------------------------
    @Override
    public boolean guardarReserva(Reserva reserva, Cliente cliente) {
        if (reserva == null || cliente == null) {
            return false;
        }

        Connection con = null;
        try {
            con = ConexionBD.abrir();
            con.setAutoCommit(false);

            // Bloquea la actividad y revalida el cupo sin contar ninguna reserva
            if (!hayCupoBloqueado(con, reserva.getIdActividad(), reserva.getFecha(),
                    reserva.getNumeroPersonas(), 0)) {
                con.rollback();
                return false;
            }

            int idCliente = obtenerOCrearCliente(con, cliente);
            reserva.setIdCliente(idCliente);

            int idReserva = insertarReserva(con, reserva);
            if (idReserva <= 0) {
                con.rollback();
                return false;
            }
            reserva.setIdReserva(idReserva);

            con.commit();
            return true;
        } catch (SQLException ex) {
            rollbackSilencioso(con);
            reportar("guardar la reserva", ex);
            return false;
        } finally {
            cerrar(con);
        }
    }

    private int insertarReserva(Connection con, Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reserva (id_actividad, id_cliente, id_usuario, "
                + "id_estado_reserva, fecha, numero_personas, tarifa, valor_total, "
                + "fecha_registro) VALUES (?, ?, ?, ?, ?, ?, ?, ?, now())";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reserva.getIdActividad());
            ps.setInt(2, reserva.getIdCliente());
            Integer idUsuario = buscarIdUsuario(con, reserva.getUsuario());
            if (idUsuario == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, idUsuario);
            }
            ps.setInt(4, EstadoReserva.ACTIVA.getId());
            ps.setDate(5, Date.valueOf(reserva.getFecha()));
            ps.setInt(6, reserva.getNumeroPersonas());
            ps.setDouble(7, reserva.getTarifa());
            ps.setDouble(8, reserva.getValorTotal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // ----------------------------------------------------------------
    // Modificacion de reserva
    // ----------------------------------------------------------------
    @Override
    public boolean actualizarReserva(Reserva reserva, Cliente cliente) {
        if (reserva == null || cliente == null || reserva.getIdReserva() <= 0) {
            return false;
        }

        Connection con = null;
        try {
            con = ConexionBD.abrir();
            con.setAutoCommit(false);

            // Solo se modifican reservas activas
            if (!reservaActivaBloqueada(con, reserva.getIdReserva())) {
                con.rollback();
                return false;
            }

            // Revalida el cupo sin contar la propia reserva
            if (!hayCupoBloqueado(con, reserva.getIdActividad(), reserva.getFecha(),
                    reserva.getNumeroPersonas(), reserva.getIdReserva())) {
                con.rollback();
                return false;
            }

            // Actualiza los datos del cliente de la reserva
            actualizarCliente(con, reserva.getIdCliente(), cliente);

            String sql = "UPDATE reserva SET fecha = ?, numero_personas = ?, "
                    + "valor_total = ? WHERE id_reserva = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(reserva.getFecha()));
                ps.setInt(2, reserva.getNumeroPersonas());
                ps.setDouble(3, reserva.getValorTotal());
                ps.setInt(4, reserva.getIdReserva());
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            return true;
        } catch (SQLException ex) {
            rollbackSilencioso(con);
            reportar("actualizar la reserva", ex);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // ----------------------------------------------------------------
    // Cancelacion de reserva
    // ----------------------------------------------------------------
    @Override
    public boolean cancelarReserva(int idReserva, String motivo, String credencialUsuario) {
        if (idReserva <= 0 || motivo == null || motivo.trim().isEmpty()) {
            return false;
        }

        Connection con = null;
        try {
            con = ConexionBD.abrir();
            con.setAutoCommit(false);

            // Verifica que la reserva este activa, bloqueando su fila
            if (!reservaActivaBloqueada(con, idReserva)) {
                con.rollback();
                return false;
            }

            // 1) Registrar la cancelacion con su motivo
            String sqlCancelacion = "INSERT INTO cancelacion_reserva "
                    + "(id_reserva, id_usuario, motivo, fecha) VALUES (?, ?, ?, now())";
            try (PreparedStatement ps = con.prepareStatement(sqlCancelacion)) {
                ps.setInt(1, idReserva);
                Integer idUsuario = buscarIdUsuario(con, credencialUsuario);
                if (idUsuario == null) {
                    ps.setNull(2, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(2, idUsuario);
                }
                ps.setString(3, motivo.trim());
                ps.executeUpdate();
            }

            // 2) Marcar la reserva como cancelada (libera los cupos y la conserva)
            String sqlReserva = "UPDATE reserva SET id_estado_reserva = ? WHERE id_reserva = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlReserva)) {
                ps.setInt(1, EstadoReserva.CANCELADA.getId());
                ps.setInt(2, idReserva);
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            return true;
        } catch (SQLException ex) {
            rollbackSilencioso(con);
            reportar("cancelar la reserva", ex);
            return false;
        } finally {
            cerrar(con);
        }
    }

    // ----------------------------------------------------------------
    // Consultas
    // ----------------------------------------------------------------
    @Override
    public List<Reserva> listarReservasActivas() {
        String sql = "SELECT " + COLUMNAS + " " + DESDE_RESERVA
                + "WHERE r.id_estado_reserva = " + EstadoReserva.ACTIVA.getId() + " "
                + "ORDER BY r.fecha ASC, r.id_reserva ASC";
        return consultarReservas(sql);
    }

    @Override
    public List<Reserva> filtrarReservasActivas(LocalDate desde, LocalDate hasta,
            Integer idActividad) {
        StringBuilder sql = new StringBuilder("SELECT ").append(COLUMNAS).append(" ")
                .append(DESDE_RESERVA)
                .append("WHERE r.id_estado_reserva = ")
                .append(EstadoReserva.ACTIVA.getId()).append(" ");
        List<Object> parametros = new ArrayList<>();
        if (desde != null) {
            sql.append("AND r.fecha >= ? ");
            parametros.add(Date.valueOf(desde));
        }
        if (hasta != null) {
            sql.append("AND r.fecha <= ? ");
            parametros.add(Date.valueOf(hasta));
        }
        if (idActividad != null && idActividad > 0) {
            sql.append("AND r.id_actividad = ? ");
            parametros.add(idActividad);
        }
        sql.append("ORDER BY r.fecha ASC, r.id_reserva ASC");
        return consultarReservas(sql.toString(), parametros.toArray());
    }

    @Override
    public Reserva buscarReserva(int idReserva) {
        String sql = "SELECT " + COLUMNAS + " " + DESDE_RESERVA
                + "WHERE r.id_reserva = ?";
        List<Reserva> lista = consultarReservas(sql, idReserva);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private List<Reserva> consultarReservas(String sql, Object... parametros) {
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        } catch (SQLException ex) {
            reportar("listar reservas", ex);
        }
        return lista;
    }

    // ----------------------------------------------------------------
    // Cliente (crear o reutilizar segun el documento)
    // ----------------------------------------------------------------
    private int obtenerOCrearCliente(Connection con, Cliente cliente) throws SQLException {
        String buscar = "SELECT id_cliente FROM cliente WHERE documento = ?";
        try (PreparedStatement ps = con.prepareStatement(buscar)) {
            ps.setString(1, cliente.getDocumento());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idCliente = rs.getInt(1);
                    actualizarCliente(con, idCliente, cliente);
                    return idCliente;
                }
            }
        }
        String insertar = "INSERT INTO cliente (documento, nombre, telefono) "
                + "VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertar,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getDocumento());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void actualizarCliente(Connection con, int idCliente, Cliente cliente)
            throws SQLException {
        String sql = "UPDATE cliente SET nombre = ?, telefono = ? WHERE id_cliente = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setInt(3, idCliente);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------
    // Utilidades de bloqueo y cupo
    // ----------------------------------------------------------------
    /**
     * Verifica si hay cupo para una actividad y fecha bloqueando la capacidad
     * de la actividad (FOR UPDATE) para que el calculo sea consistente mientras
     * dura la transaccion.
     */
    private boolean hayCupoBloqueado(Connection con, int idActividad, LocalDate fecha,
            int personas, int idReservaExcluir) throws SQLException {
        Integer capacidad = capacidadBloqueada(con, idActividad);
        if (capacidad == null) {
            return false;
        }
        int reservadas = personasReservadasEnTransaccion(con, idActividad, fecha, idReservaExcluir);
        return personas <= (capacidad - reservadas);
    }

    private Integer capacidadBloqueada(Connection con, int idActividad) throws SQLException {
        String sql = "SELECT capacidad FROM actividad WHERE id_actividad = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int cap = rs.getInt(1);
                    return rs.wasNull() ? null : cap;
                }
                return null;
            }
        }
    }

    private int personasReservadasEnTransaccion(Connection con, int idActividad,
            LocalDate fecha, int idReservaExcluir) throws SQLException {
        String sql = "SELECT COALESCE(SUM(numero_personas), 0) FROM reserva "
                + "WHERE id_actividad = ? AND fecha = ? AND id_estado_reserva = ? "
                + "AND id_reserva <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setInt(3, EstadoReserva.ACTIVA.getId());
            ps.setInt(4, idReservaExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Indica si la reserva existe y esta activa, bloqueando su fila.
     */
    private boolean reservaActivaBloqueada(Connection con, int idReserva) throws SQLException {
        String sql = "SELECT id_estado_reserva FROM reserva WHERE id_reserva = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == EstadoReserva.ACTIVA.getId();
            }
        }
    }

    private Integer buscarIdUsuario(Connection con, String credencial) throws SQLException {
        if (credencial == null) {
            return null;
        }
        String sql = "SELECT id_usuario FROM usuario WHERE usuario = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, credencial);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    // ----------------------------------------------------------------
    // Mapeo de ResultSet
    // ----------------------------------------------------------------
    private Actividad mapearActividad(ResultSet rs) throws SQLException {
        Actividad actividad = new Actividad();
        actividad.setIdActividad(rs.getInt("id_actividad"));
        actividad.setNombre(rs.getString("nombre"));
        actividad.setTipoRecorrido(rs.getString("tipo_recorrido"));
        actividad.setDescripcion(rs.getString("descripcion"));
        double tarifa = rs.getDouble("tarifa");
        actividad.setTarifa(rs.wasNull() ? null : tarifa);
        int capacidad = rs.getInt("capacidad");
        actividad.setCapacidad(rs.wasNull() ? null : capacidad);
        actividad.setActiva(rs.getBoolean("activa"));
        return actividad;
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Reserva reserva = new Reserva();
        reserva.setIdReserva(rs.getInt("id_reserva"));
        reserva.setIdActividad(rs.getInt("id_actividad"));
        reserva.setIdCliente(rs.getInt("id_cliente"));
        reserva.setNombreActividad(rs.getString("actividad"));
        reserva.setNombreCliente(rs.getString("cliente"));
        reserva.setDocumentoCliente(rs.getString("documento"));
        reserva.setTelefonoCliente(rs.getString("telefono"));
        reserva.setUsuario(rs.getString("usuario"));
        Date fecha = rs.getDate("fecha");
        if (fecha != null) {
            reserva.setFecha(fecha.toLocalDate());
        }
        reserva.setNumeroPersonas(rs.getInt("numero_personas"));
        reserva.setTarifa(rs.getDouble("tarifa"));
        reserva.setValorTotal(rs.getDouble("valor_total"));
        Timestamp registro = rs.getTimestamp("fecha_registro");
        if (registro != null) {
            reserva.setFechaRegistro(registro.toLocalDateTime());
        }
        reserva.setEstado(EstadoReserva.desdeTexto(rs.getString("estado")));
        reserva.setMotivoCancelacion(rs.getString("motivo"));
        return reserva;
    }

    // ----------------------------------------------------------------
    // Utilidades de conexion
    // ----------------------------------------------------------------
    private void rollbackSilencioso(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignore) {
                // nada mas que hacer
            }
        }
    }

    private void cerrar(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ignore) {
                // nada mas que hacer
            }
        }
    }

    private void reportar(String operacion, SQLException ex) {
        new Mensaje().mostrarError("Error de base de datos al " + operacion
                + ":\n" + ex.getMessage());
    }
}
