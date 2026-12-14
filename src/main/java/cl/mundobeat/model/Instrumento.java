package cl.mundobeat.model;

import cl.mundobeat.interfaces.Mantenible;

public class Instrumento  extends Producto implements Mantenible {
    private String marca;
    private String modelo;
    private String tipoInstrumento;
    public Instrumento(String codigo, String nombre, double precio, int stock,
                       String marca, String modelo, String tipoInstrumento) {

        super(codigo, nombre, precio, stock);

        setMarca(marca);
        setModelo(modelo);
        setTipoInstrumento(tipoInstrumento);
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo no puede ser nulo ni estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca==null || marca.trim().isEmpty()){
            throw new IllegalArgumentException("La marca no puede ser nula ni estar vacío.");
        }
        this.marca = marca.trim();
    }

    public String getTipoInstrumento() {
        return tipoInstrumento;
    }

    public void setTipoInstrumento(String tipoInstrumento) {
        if (tipoInstrumento==null || tipoInstrumento.trim().isEmpty()){
            throw new IllegalArgumentException("El tipo de instrumento no puede ser nulo ni estar vacío.");
        }
        this.tipoInstrumento = tipoInstrumento.trim();
    }

    @Override
    public double calcularPrecioFinal() {
        double porcentaje;

        if (marca.equalsIgnoreCase("Fender")) {
            porcentaje = 0.15;
        } else if (marca.equalsIgnoreCase("Gibson")) {
            porcentaje = 0.20;
        } else if (marca.equalsIgnoreCase("Yamaha")) {
            porcentaje = 0.10;
        } else {
            porcentaje = 0.05;
        }

        return getPrecio() * (1 + porcentaje);
    }

    @Override
    public double calcularCostoMantencion() {
        return 15000;
    }

    @Override
    public String descripcionMantencion() {
        return "Mantención de instrumento: ajuste, calibración y revisión general.";
    }
}
