package cl.mundobeat.model;

public class Accesorio extends Producto {
    private String categoria;
    private String material;

    public Accesorio (String codigo, String nombre, double precio, int stock, String categoria, String material){
        super(codigo, nombre, precio, stock);

        setCategoria(categoria);
        setMaterial(material);

    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría del accesorio no debe estar vacía");
        }
        this.categoria = categoria.trim();
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new IllegalArgumentException("El material del accesorio no debe estar vacío");
        }
        this.material = material.trim();
    }

    @Override
    public double calcularPrecioFinal() {
        double porcentaje;
        if (categoria.trim().equalsIgnoreCase("Cables")){
            porcentaje=-0.05;
        }else if (categoria.trim().equalsIgnoreCase("Fundas")){
            porcentaje=0.10;
        }else if (categoria.trim().equalsIgnoreCase("Estuches")){
            porcentaje=0.10;
        }else if (categoria.trim().equalsIgnoreCase("Soporte")){
            porcentaje=0.08;
        }else{porcentaje=0.03;}
        if( material.trim().equalsIgnoreCase("Cuero")){
            porcentaje+=0.05;
        }
        return getPrecio() * (1 + porcentaje);
    }
}
