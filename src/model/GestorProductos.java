package model;

import java.util.List;

public class GestorProductos extends GestorGenerico<Producto> {

    public GestorProductos() {
        super();
    }

    public List<Producto> getProductos() {
        return elementos;
    }

    @Override
    public boolean agregar(Producto p) {
        if (p == null) {
            return false;
        }

        for (Producto prod : elementos) {
            if (prod.getId() == p.getId()) {
                // ID duplicado
                return false;
            }
        }

        return elementos.add(p);
    }

    // Por compatibilidad con el resto del código
    public boolean agregarProducto(Producto p) {
        return agregar(p);
    }

    public Producto buscarPorId(int id) {

        for (Producto prod : elementos) {
            if (prod.getId() == id) {
                return prod;
            }
        }

        return null;
    }

    public boolean eliminarPorId(int id) {

        Producto prod = buscarPorId(id);

        if (prod != null) {
            elementos.remove(prod);
            return true;
        }

        return false;
    }

    public double calcularTotalConIva() {

        double total = 0.0;

        for (Producto p : elementos) {
            total += p.getPrecioConIva();
        }

        return total;
    }
}
