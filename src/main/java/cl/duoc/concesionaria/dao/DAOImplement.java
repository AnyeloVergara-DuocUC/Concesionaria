
package cl.duoc.concesionaria.dao;

import cl.duoc.concesionaria.conexion.ConexionBD;
import cl.duoc.concesionaria.model.Sucursal;
import cl.duoc.concesionaria.model.Vehiculo;
import cl.duoc.concesionaria.model.VehiculoNuevo;
import cl.duoc.concesionaria.model.VehiculoUsado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DAOImplement implements DAO {

    private static final String SQL_SELECT_ALL = "SELECT * FROM vehiculo ORDER BY id";

    private static final String SQL_SELECT_SUCURSALES =
            "SELECT * FROM sucursal ORDER BY codigo_sucursal";

    private static final String SQL_INSERT_NUEVO =
            "INSERT INTO vehiculo (patente, marca, modelo, anio_fabricacion, precio_base, estado, codigo_sucursal, " +
                    "id_tipo, garantia_extendida, tipo_motor, incluye_seguro) VALUES (?, ?, ?, ?, ?, ?, ?, 1, ?, ?, ?)";

    private static final String SQL_INSERT_USADO =
            "INSERT INTO vehiculo (patente, marca, modelo, anio_fabricacion, precio_base, estado, codigo_sucursal, " +
                    "id_tipo, kilometraje, certificado_unico_dueno) VALUES (?, ?, ?, ?, ?, ?, ?, 2, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE vehiculo SET patente = ?, marca = ?, modelo = ?, anio_fabricacion = ?, precio_base = ?, " +
                    "estado = ?, codigo_sucursal = ?, garantia_extendida = ?, tipo_motor = ?, incluye_seguro = ?, " +
                    "kilometraje = ?, certificado_unico_dueno = ? WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM vehiculo WHERE id = ?";

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        List<Sucursal> sucursales = obtenerSucursales();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vehiculo vehiculo;

                int id = rs.getInt("id");
                String patente = rs.getString("patente");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int anio = rs.getInt("anio_fabricacion");
                int precioBase = rs.getInt("precio_base");
                String estado = rs.getString("estado");

                Sucursal sucursal = buscarSucursal(sucursales, rs.getString("codigo_sucursal"));
                int tipo = rs.getInt("id_tipo");

                if (tipo == 1) {
                    int garantia = rs.getInt("garantia_extendida");
                    String motor = rs.getString("tipo_motor");
                    boolean seguro = rs.getBoolean("incluye_seguro");

                    vehiculo = new VehiculoNuevo(patente, marca, modelo, anio, precioBase,
                            estado, sucursal, garantia, motor, seguro);
                } else {
                    int kilometraje = rs.getInt("kilometraje");
                    boolean unicoDueno = rs.getBoolean("certificado_unico_dueno");

                    vehiculo = new VehiculoUsado(patente, marca, modelo, anio, precioBase,
                            estado, sucursal, kilometraje, unicoDueno);
                }

                vehiculo.setId(id);
                vehiculos.add(vehiculo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los vehículos: " + e.getMessage(), e);
        }

        return vehiculos;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = (vehiculo instanceof VehiculoNuevo) ? SQL_INSERT_NUEVO : SQL_INSERT_USADO;

        try (Connection con = ConexionBD.getConnection()) {
            validarReglasCapacidad(con, vehiculo, true);

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                asignarDatosComunes(ps, vehiculo);

                if (vehiculo instanceof VehiculoNuevo nuevo) {
                    ps.setInt(8, nuevo.getGarantiaExtendida());
                    ps.setString(9, nuevo.getTipoMotor());
                    ps.setBoolean(10, nuevo.isIncluyeSeguro());
                } else {
                    VehiculoUsado usado = (VehiculoUsado) vehiculo;
                    ps.setInt(8, usado.getKilometraje());
                    ps.setBoolean(9, usado.isCertificadoUnicoDueno());
                }

                ps.executeUpdate();

                try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        vehiculo.setId(rsKeys.getInt(1));
                    }
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Error al insertar el vehículo: la patente "
                    + vehiculo.getPatente() + " ya existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            validarReglasCapacidad(con, vehiculo, false);

            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
                asignarDatosComunes(ps, vehiculo);

                if (vehiculo instanceof VehiculoNuevo nuevo) {
                    ps.setInt(8, nuevo.getGarantiaExtendida());
                    ps.setString(9, nuevo.getTipoMotor());
                    ps.setBoolean(10, nuevo.isIncluyeSeguro());
                    ps.setNull(11, Types.INTEGER);
                    ps.setNull(12, Types.BOOLEAN);
                } else {
                    VehiculoUsado usado = (VehiculoUsado) vehiculo;
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.VARCHAR);
                    ps.setNull(10, Types.BOOLEAN);
                    ps.setInt(11, usado.getKilometraje());
                    ps.setBoolean(12, usado.isCertificadoUnicoDueno());
                }

                ps.setInt(13, vehiculo.getId());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("Error al actualizar el vehículo: no existe el ID "
                            + vehiculo.getId() + ".");
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Error al actualizar el vehículo: la patente "
                    + vehiculo.getPatente() + " ya existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Error al eliminar el vehículo: no existe el ID " + id + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Sucursal> obtenerSucursales() throws PersistenciaException {
        List<Sucursal> sucursales = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_SUCURSALES);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sucursales.add(new Sucursal(
                        rs.getString("codigo_sucursal"),
                        rs.getString("nombre"),
                        rs.getString("direccion"),
                        rs.getString("telefono")));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener las sucursales: " + e.getMessage(), e);
        }

        return sucursales;
    }

    private void validarReglasCapacidad(Connection con, Vehiculo v, boolean esNuevo) throws SQLException, PersistenciaException {
        int idExcluir = esNuevo ? -1 : v.getId();

        String sqlR2 = "SELECT COUNT(*) FROM vehiculo WHERE codigo_sucursal = ? AND id <> ?";
        try (PreparedStatement ps = con.prepareStatement(sqlR2)) {
            ps.setString(1, v.getSucursal().getCodigoSucursal());
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= 10) {
                    throw new PersistenciaException("La sucursal " + v.getSucursal().getNombre() + " ya alcanzó el máximo de 10 vehículos.");
                }
            }
        }

        if (!"Entregado".equalsIgnoreCase(v.getEstado())) {
            int idTipo = (v instanceof VehiculoNuevo) ? 1 : 2;
            int limite = (idTipo == 1) ? 15 : 20;
            String tipoNombre = (idTipo == 1) ? "VehiculoNuevo" : "VehiculoUsado";

            String sqlR3 = "SELECT COUNT(*) FROM vehiculo WHERE id_tipo = ? AND estado <> 'Entregado' AND id <> ?";
            try (PreparedStatement ps = con.prepareStatement(sqlR3)) {
                ps.setInt(1, idTipo);
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= limite) {
                        throw new PersistenciaException("Se alcanzó el máximo de " + limite + " unidades activas para " + tipoNombre + ".");
                    }
                }
            }
        }
    }

    private Sucursal buscarSucursal(List<Sucursal> sucursales, String codigo) throws PersistenciaException {
        for (Sucursal s : sucursales) {
            if (s.getCodigoSucursal().equals(codigo)) {
                return s;
            }
        }
        throw new PersistenciaException("No se encontró la sucursal " + codigo + ".");
    }

    private void asignarDatosComunes(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setString(1, v.getPatente());
        ps.setString(2, v.getMarca());
        ps.setString(3, v.getModelo());
        ps.setInt(4, v.getAnioFabricacion());
        ps.setInt(5, v.getPrecioBase());
        ps.setString(6, v.getEstado());
        ps.setString(7, v.getSucursal().getCodigoSucursal());
    }
}