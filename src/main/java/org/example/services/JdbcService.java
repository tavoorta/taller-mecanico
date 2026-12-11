package org.example.services;

import org.example.models.CitaJson;
import org.example.models.ClienteJson;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Servicio JDBC: importación de clientes, registro de citas y facturación.
 */
public class JdbcService {

    private final DataSource ds;

    public JdbcService(DataSource ds) {
        this.ds = ds;
    }

    /**
     * H3. Importa los clientes y sus citas a la base de datos. Solo inserta los clientes que no
     * existen (mismo nombre y misma persona de contacto).
     *
     * @param clientes clientes leídos del fichero JSON
     * @return número de clientes insertados
     * @throws NullPointerException si la lista es {@code null}
     * @throws RuntimeException     si se produce un error de base de datos
     */
    public int importarClientes(List<ClienteJson> clientes) {
        if (clientes == null) {
            throw new NullPointerException("clientes cannot be null");
        }

        int insertados = 0;
        try (Connection conn = ds.getConnection()) {
            for (ClienteJson cliente : clientes) {
                if (existeCliente(conn, cliente)) {
                    continue;
                }
                Long idCliente = insertarCliente(conn, cliente);
                for (CitaJson cita : cliente.citas()) {
                    insertarCita(conn, cita, idCliente);
                }
                insertados++;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return insertados;
    }

    /**
     * H4. Registra una cita para un cliente existente y actualiza su última cita en una única
     * transacción: se hacen las dos operaciones o ninguna.
     *
     * @param idCliente identificador del cliente
     * @param fecha     fecha de la cita
     * @param motivo    motivo de la cita
     * @param importe   importe de la cita
     * @throws NullPointerException     si el cliente, la fecha o el importe son {@code null}
     * @throws IllegalArgumentException si el cliente no existe
     * @throws RuntimeException         si se produce un error de base de datos
     */
    public void registrarCita(Long idCliente, LocalDate fecha, String motivo, BigDecimal importe) {
        if (idCliente == null || fecha == null || importe == null) {
            throw new NullPointerException("idCliente, fecha and importe cannot be null");
        }

        String sqlCliente = "update cliente set ultima_cita=? where id=?";
        String sqlCita = "insert into cita (fecha, motivo, importe, cliente_id) values (?,?,?,?)";

        try (Connection conn = ds.getConnection()) {

            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pst = conn.prepareStatement(sqlCliente)) {
                    pst.setDate(1, Date.valueOf(fecha));
                    pst.setLong(2, idCliente);
                    if (pst.executeUpdate() == 0) {
                        conn.rollback();
                        throw new IllegalArgumentException("cliente " + idCliente + " does not exist");
                    }
                }

                try (PreparedStatement pst = conn.prepareStatement(sqlCita)) {
                    pst.setDate(1, Date.valueOf(fecha));
                    pst.setString(2, motivo);
                    pst.setBigDecimal(3, importe);
                    pst.setLong(4, idCliente);
                    pst.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {

                conn.rollback();
                throw new RuntimeException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * H5. Calcula el importe total facturado a cada cliente.
     *
     * @return importe total por identificador de cliente, ordenado por identificador
     * @throws RuntimeException si se produce un error de base de datos
     */
    public Map<Long, BigDecimal> facturacionPorCliente() {
        String sql = "select cliente_id, sum(importe) as total from cita " +
                     "group by cliente_id order by cliente_id";

        Map<Long, BigDecimal> facturacion = new TreeMap<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getLong("cliente_id"), rs.getBigDecimal("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return facturacion;
    }

    private boolean existeCliente(Connection conn, ClienteJson cliente) throws SQLException {
        String sql = "select count(*) from cliente where nombre=? and persona_contacto=?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, cliente.nombre());
            pst.setString(2, cliente.personaContacto());

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Long insertarCliente(Connection conn, ClienteJson cliente) throws SQLException {
        String sql = "insert into cliente (nombre, tipo, fecha_alta, persona_contacto, " +
                     "telefono_contacto, ultima_cita) values (?,?,?,?,?,?)";

        try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, cliente.nombre());
            pst.setString(2, cliente.tipo());
            pst.setDate(3, cliente.fechaAlta() != null ? Date.valueOf(LocalDate.parse(cliente.fechaAlta())) : null);
            pst.setString(4, cliente.personaContacto());
            pst.setString(5, cliente.telefonoContacto());
            pst.setDate(6, cliente.ultimaCita() != null ? Date.valueOf(LocalDate.parse(cliente.ultimaCita())) : null);
            pst.executeUpdate();

            Long idCliente = null;
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    idCliente = rs.getLong(1);
                }
            }
            return idCliente;
        }
    }

    private void insertarCita(Connection conn, CitaJson cita, Long idCliente) throws SQLException {
        String sql = "insert into cita (fecha, motivo, importe, cliente_id) values (?,?,?,?)";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDate(1, Date.valueOf(LocalDate.parse(cita.fecha())));
            pst.setString(2, cita.motivo());
            pst.setBigDecimal(3, cita.importe());
            pst.setLong(4, idCliente);
            pst.executeUpdate();
        }
    }
}
