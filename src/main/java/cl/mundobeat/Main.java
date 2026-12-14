package cl.mundobeat;

import cl.mundobeat.model.Accesorio;
import cl.mundobeat.model.Producto;
import cl.mundobeat.model.Amplificador;
import cl.mundobeat.model.Instrumento;
import cl.mundobeat.interfaces.Mantenible;
import java.util.ArrayList;
import cl.mundobeat.model.Cliente;
import cl.mundobeat.model.DetalleVenta;
import java.time.LocalDate;
import cl.mundobeat.model.Venta;
import cl.mundobeat.model.Mantencion;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        // Cliente de prueba
        Cliente cliente = new Cliente(
                1,
                "Juan Perez",
                "11.111.111-1",
                "juan@gmail.com",
                "912345678"
        );

// Instrumento
        Instrumento guitarra = new Instrumento(
                "INS010", "Guitarra Fender", 300000, 5,
                "Fender", "Stratocaster", "Cuerda"
        );

// Amplificador
        Amplificador amplificador = new Amplificador(
                "AMP010", "Amplificador Vox", 400000, 3,
                100, "Valvular"
        );

// Crear mantenciones
        Mantencion mantencion1 = new Mantencion(
                1, LocalDate.now(), cliente, guitarra
        );

        Mantencion mantencion2 = new Mantencion(
                2, LocalDate.now(), cliente, amplificador
        );

// Mostrar resultados
        System.out.println("MANTENCION 1");
        System.out.println(mantencion1.getDescripcion());
        System.out.println("Costo: $" + mantencion1.getCosto());

        System.out.println("\nMANTENCION 2");
        System.out.println(mantencion2.getDescripcion());
        System.out.println("Costo: $" + mantencion2.getCosto());
    }
}