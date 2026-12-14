package cl.mundobeat.model;
import cl.mundobeat.interfaces.Mantenible;

public class Amplificador extends Producto implements Mantenible{
    private int potencia;
    private String tipoAmplificacion;

    public Amplificador(String codigo, String nombre, double precio, int stock,
                        int potencia, String tipoAmplificacion) {

        super(codigo, nombre, precio, stock);

        setPotencia(potencia);
        this.tipoAmplificacion = tipoAmplificacion.trim();
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) {
        if (potencia < 0) {
            throw new IllegalArgumentException("La potencia del amplificador no puede ser un valor negativo");
        }
        this.potencia = potencia;
    }

    public String getTipoAmplificacion() {

        return tipoAmplificacion;
    }

    public void setTipoAmplificacion(String tipoAmplificacion) {
        if (tipoAmplificacion == null || tipoAmplificacion.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de amplificación no puede estar vacío");
        }
        this.tipoAmplificacion = tipoAmplificacion.trim();
    }


    @Override
    public double calcularPrecioFinal() {
        double porcentaje;
        if (potencia >= 100) {
            porcentaje = 0.15;
        } else {
            porcentaje = 0.05;
        }
        if (tipoAmplificacion.equalsIgnoreCase("Valvular")) {
            porcentaje += 0.10;
        }

        return getPrecio() * (1 + porcentaje);
    }

    @Override
    public double calcularCostoMantencion() {
        return 25000;
    }

    @Override
    public String descripcionMantencion() {
        return "Mantención de amplificador: revisión electrónica y comprobación de funcionamiento.";
    }
}
