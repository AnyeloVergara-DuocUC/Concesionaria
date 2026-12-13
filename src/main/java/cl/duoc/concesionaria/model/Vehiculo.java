package cl.duoc.concesionaria.model;

import java.util.List;


public abstract class Vehiculo implements Financiable {

    public static final List<String> MARCAS_PERMITIDAS = List.of(
            "Toyota", "Hyundai", "Kia", "Mazda", "Chevrolet", "Suzuki"
    );

    public static final List<String> ESTADOS_PERMITIDOS = List.of(
            "Disponible", "Reservado", "Entregado"
    );

    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private int precioBase;
    private String estado;
    private Sucursal sucursal;

    protected Vehiculo(String patente, String marca, String modelo, int anioFabricacion,
                       int precioBase, String estado, Sucursal sucursal) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setPrecioBase(precioBase);
        setEstado(estado == null || estado.isBlank() ? "Disponible" : estado);
        setSucursal(sucursal);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        if (patente == null || !patente.trim().toUpperCase().matches("^[A-Z]{4}-[0-9]{2}$")) {
            throw new IllegalArgumentException("La patente debe tener formato XXXX-99 (ej: GHTR-45).");
        }
        this.patente = patente.trim().toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || !MARCAS_PERMITIDAS.contains(marca.trim())) {
            throw new IllegalArgumentException("Marca inválida. Permitidas: " + String.join(", ", MARCAS_PERMITIDAS) + ".");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 2000 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 2000 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < 1_000_000 || precioBase > 10_000_000) {
            throw new IllegalArgumentException("El precio base debe estar entre $1.000.000 y $10.000.000 CLP.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_PERMITIDOS.contains(estado.trim())) {
            throw new IllegalArgumentException("Estado inválido. Permitidos: Disponible, Reservado, Entregado.");
        }
        this.estado = estado.trim();
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public void setSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException("Debe seleccionar una sucursal.");
        }
        this.sucursal = sucursal;
    }


    public abstract String getTipo();


    public abstract double calcularPrecioFinal();

    @Override
    public double calcularCuotaMensual(int meses, double pie) {
        double precioFinal = calcularPrecioFinal();
        if (meses <= 0) {
            throw new IllegalArgumentException("La cantidad de meses debe ser mayor que cero.");
        }
        if (pie < 0 || pie >= precioFinal) {
            throw new IllegalArgumentException("El pie debe ser mayor o igual a 0 y menor al precio final.");
        }
        double montoFinanciar = precioFinal - pie;
        double tasaMensual = 0.012;
        return (montoFinanciar * tasaMensual) / (1 - Math.pow(1 + tasaMensual, -meses));
    }
}