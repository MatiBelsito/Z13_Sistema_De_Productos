package model;

import java.util.ArrayList;
import java.util.List;

public class GestorGenerico<T> {

    protected List<T> elementos;

    public GestorGenerico() {
        this.elementos = new ArrayList<>();
    }

    public List<T> getElementos() {
        return elementos;
    }

    public boolean agregar(T t) {
        if (t == null) return false;
        return elementos.add(t);
    }

    public boolean eliminar(T t) {
        if (t == null) return false;
        return elementos.remove(t);
    }

    public boolean estaVacio() {
        return elementos.isEmpty();
    }

    public int cantidad() {
        return elementos.size();
    }
}
