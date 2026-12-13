package cl.duoc.concesionaria.model;


public class VehiculoUsado extends Vehiculo {

    public static final String TIPO = "VehiculoUsado";

    private static final double DESCUENTO_POR_KM = 20;
    private static final double BONO_UNICO_DUENO = 300_000;

    private int kilometraje;
    private boolean certificadoUnicoDueno;

    public VehiculoUsado(String patente, String marca, String modelo, int anioFabricacion,
                         int precioBase, String estado, Sucursal sucursal,
                         int kilometraje, boolean certificadoUnicoDueno) {
        super(patente, marca, modelo, anioFabricacion, precioBase, estado, sucursal);
        setKilometraje(kilometraje);
        this.certificadoUnicoDueno = certificadoUnicoDueno;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        if (kilometraje < 100 || kilometraje > 100_000) {
            throw new IllegalArgumentException("El kilometraje debe estar entre 100 y 100.000 km.");
        }
        this.kilometraje = kilometraje;
    }

    public boolean isCertificadoUnicoDueno() {
        return certificadoUnicoDueno;
    }

    public void setCertificadoUnicoDueno(boolean certificadoUnicoDueno) {
        this.certificadoUnicoDueno = certificadoUnicoDueno;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioBase() - (DESCUENTO_POR_KM * kilometraje);
        if (certificadoUnicoDueno) {
            total += BONO_UNICO_DUENO;
        }
        double minimoPermitido = getPrecioBase() * 0.5;
        return Math.max(total, minimoPermitido);
    }
}