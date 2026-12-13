package cl.duoc.concesionaria.model;


public class Sucursal {

    private String codigoSucursal;
    private String nombre;
    private String direccion;
    private String telefono;

    public Sucursal(String codigoSucursal, String nombre, String direccion, String telefono) {
        setCodigoSucursal(codigoSucursal);
        setNombre(nombre);
        setDireccion(direccion);
        setTelefono(telefono);
    }

    public String getCodigoSucursal() {
        return codigoSucursal;
    }

    public void setCodigoSucursal(String codigoSucursal) {
        if (codigoSucursal == null || !codigoSucursal.trim().toUpperCase().matches("^SUC-[0-9]{2}$")) {
            throw new IllegalArgumentException("El código de sucursal debe tener formato SUC-99 (ej: SUC-01).");
        }
        this.codigoSucursal = codigoSucursal.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la sucursal no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección de la sucursal no puede estar vacía.");
        }
        this.direccion = direccion.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return codigoSucursal + " - " + nombre;
    }
}