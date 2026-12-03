package com.derekposadas.taskflow.dao;

import com.derekposadas.taskflow.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Utilidades comunes de los DAO: consultas con parámetros, actualizaciones y
 * transacciones. Todos los errores salen como {@link com.derekposadas.taskflow.TaskFlowException}
 * con un mensaje para el usuario, en lugar de quedarse en la consola.
 */
abstract class BaseDAO {

    @FunctionalInterface
    protected interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    protected interface Operacion<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }

    /** Se pide en cada operación para que, si la conexión se ha caído, se vuelva a abrir. */
    protected Connection conexion() {
        return DatabaseConnection.getInstance().getConnection();
    }

    protected <T> List<T> consultar(String accion, String sql, Mapeador<T> mapeador, Object... params) {
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            asignar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapeador.mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw ErroresOracle.traducir(e, accion);
        }
    }

    protected <T> T consultarUno(String accion, String sql, Mapeador<T> mapeador, Object... params) {
        List<T> lista = consultar(accion, sql, mapeador, params);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Ejecuta un INSERT, UPDATE o DELETE y devuelve las filas afectadas. */
    protected int actualizar(String accion, String siDuplicado, String sql, Object... params) {
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            asignar(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresOracle.traducir(e, accion, siDuplicado);
        }
    }

    /** Ejecuta varias sentencias como una sola: o se aplican todas o ninguna. */
    protected <T> T enTransaccion(String accion, Operacion<T> operacion) {
        Connection c = conexion();
        try {
            c.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(c);
                c.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw ErroresOracle.traducir(e, accion);
        }
    }

    protected static int ejecutar(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            asignar(ps, params);
            return ps.executeUpdate();
        }
    }

    /**
     * Asigna los parámetros. {@code null} se guarda como NULL; las fechas de
     * {@code java.util.Date} se convierten a {@code java.sql.Date}.
     */
    private static void asignar(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (p instanceof Date fecha && !(p instanceof java.sql.Date)) {
                ps.setDate(i + 1, new java.sql.Date(fecha.getTime()));
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    /** Los id opcionales del modelo usan 0 para "sin asignar"; en la base de datos es NULL. */
    protected static Integer idONulo(int id) {
        return id > 0 ? id : null;
    }
}
