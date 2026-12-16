package cl.duoc.concesionaria.dao;

import cl.duoc.concesionaria.model.Sucursal;
import cl.duoc.concesionaria.model.Vehiculo;

import java.util.List;

/**
 * Operaciones de almacenamiento que utilizan las ventanas.
 * <p>
 * Si una operación no puede completarse, lanza PersistenciaException con un
 * mensaje que indica qué operación falló; la ventana muestra ese mensaje en
 * lblMensaje.
 */
public interface DAO {

    /**
     * @return todos los vehículos almacenados, cada uno como objeto de su tipo
     *         (VehiculoNuevo o VehiculoUsado), con todos sus datos, su sucursal
     *         y su identificador.
     */
    List<Vehiculo> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un registro nuevo con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    /**
     * Modifica todos los datos del registro que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    /**
     * Elimina el registro con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;

    /**
     * carga las sucursales almacenadas, para llenar el ComboBox de sucursales.
     */
    List<Sucursal> obtenerSucursales() throws PersistenciaException;
}