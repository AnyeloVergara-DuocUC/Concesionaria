package cl.duoc.concesionaria.model;

import java.util.List;


public class VehiculoNuevo extends Vehiculo {

    public static final String TIPO = "VehiculoNuevo";
    public static final List<String> MOTORES_PERMITIDOS = List.of("Gasolina", "Híbrido", "Eléctrico");

    private static final double VALOR_ANIO_GARANTIA = 350_000;
    private static final double VALOR_SEGURO = 450_000;
    private static final double BONO_ECOLOGICO = 500_000;

    private int garantiaExtendida;
    private String tipoMotor;
    private boolean incluyeSeguro;

    public VehiculoNuevo(String patente, String marca, String modelo, int anioFabricacion,
                         int precioBase, String estado, Sucursal sucursal,
                         int garantiaExtendida, String tipoMotor, boolean incluyeSeguro) {
        super(patente, marca, modelo, anioFabricacion, precioBase, estado, sucursal);
        setGarantiaExtendida(garantiaExtendida);
        setTipoMotor(tipoMotor);
        this.incluyeSeguro = incluyeSeguro;
    }

    public int getGarantiaExtendida() {
        return garantiaExtendida;
    }

    public void setGarantiaExtendida(int garantiaExtendida) {
        if (garantiaExtendida < 1 || garantiaExtendida > 5) {
            throw new IllegalArgumentException("La garantía extendida debe estar entre 1 y 5 años.");
        }
        this.garantiaExtendida = garantiaExtendida;
    }

    public String getTipoMotor() {
        return tipoMotor;
    }

    public void setTipoMotor(String tipoMotor) {
        if (tipoMotor == null || !MOTORES_PERMITIDOS.contains(tipoMotor.trim())) {
            throw new IllegalArgumentException("Tipo de motor inválido. Permitidos: Gasolina, Híbrido, Eléctrico.");
        }
        this.tipoMotor = tipoMotor.trim();
    }

    public boolean isIncluyeSeguro() {
        return incluyeSeguro;
    }

    public void setIncluyeSeguro(boolean incluyeSeguro) {
        this.incluyeSeguro = incluyeSeguro;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double total = getPrecioBase() + (VALOR_ANIO_GARANTIA * garantiaExtendida);
        if (incluyeSeguro) {
            total += VALOR_SEGURO;
        }
        if ("Híbrido".equalsIgnoreCase(tipoMotor) || "Eléctrico".equalsIgnoreCase(tipoMotor)) {
            total -= BONO_ECOLOGICO;
        }
        return total;
    }
}