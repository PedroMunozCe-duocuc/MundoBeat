package cl.mundobeat.model;

public class Cliente {
    private int idCliente;
    private String nombre;
    private String rut;
    private String correo;
    private String telefono;


    public Cliente(int idCliente, String nombre, String rut,
                   String correo, String telefono) {

        setIdCliente(idCliente);
        setNombre(nombre);
        setRut(rut);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public Cliente(String nombre, String rut,
                   String correo, String telefono) {

        setNombre(nombre);
        setRut(rut);
        setCorreo(correo);
        setTelefono(telefono);
    }
    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
            if (idCliente <= 0) {
                throw new IllegalArgumentException("El id de cliente  no puede ser negativo");
            }
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre==null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo==null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")){
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido");
        }
        this.correo = correo;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut ==null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El rut del cliente no puede estar vacío ni ser nulo");
        }
        this.rut = rut.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono ==null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de teléfono no puede estar vacío ni ser nulo");
        }
        this.telefono = telefono.trim();
    }
}
