package model;

import java.io.Serializable;

public class Producto implements Serializable {

    private static int contador = 0;

    private int id;
    private String nombre;
    private double precio;
    private double iva; // porcentaje, ej: 21

    // Constructor normal (para altas desde la app)
    public Producto(String nombre, double precio, double iva) {
        this.id = ++contador;
        this.nombre = nombre;
        this.precio = precio;
        this.iva = iva;
    }

    // Constructor con ID (para cargar desde archivo)
    public Producto(int id, String nombre, double precio, double iva) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.iva = iva;

        // Aseguro que el contador siga desde el mayor ID
        if (id > contador) {
            contador = id;
        }
    }

    public int getId() {
        return id;
    }

    public double getPrecio() {
        return precio;
    }

    public double getPrecioConIva() {
        return precio + (precio * iva / 100);
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getIva() {
        return iva;
    }

    public void setIva(double iva) {
        this.iva = iva;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precio +
                ", iva=" + iva +
                '}';
    }
    
        public static void reiniciarContadorDesdeLista(java.util.List<Producto> lista) {
        int max = 0;
        if (lista != null) {
            for (Producto p : lista) {
                if (p.getId() > max) {
                    max = p.getId();
                }
            }
        }
        contador = max;
    }

}
