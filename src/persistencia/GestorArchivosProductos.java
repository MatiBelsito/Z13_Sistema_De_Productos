package persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Producto;

public class GestorArchivosProductos {

    private String archivoTexto;
    private String archivoBinario;

    public GestorArchivosProductos(String archivoTexto, String archivoBinario) {
        this.archivoTexto = archivoTexto;
        this.archivoBinario = archivoBinario;
    }

    // =========================
    // TEXTO
    // =========================

    public List<Producto> leerDesdeTexto() {
        List<Producto> lista = new ArrayList<>();
        File archivo = new File(archivoTexto);
        if (!archivo.exists()) {
            return lista;
        }

        BufferedReader br = null;

        try {
            br = new BufferedReader(new FileReader(archivo));
            String linea;
            while ((linea = br.readLine()) != null) {
                // Formato: id;nombre;precio;iva
                String[] partes = linea.split(";");
                if (partes.length == 4) {
                    int id = Integer.parseInt(partes[0]);
                    String nombre = partes[1];
                    double precio = Double.parseDouble(partes[2]);
                    double iva = Double.parseDouble(partes[3]);
                    Producto p = new Producto(id, nombre, precio, iva);
                    lista.add(p);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al leer archivo de texto: " + e.getMessage());
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                }
            }
        }

        return lista;
    }

    public void guardarTodosEnTexto(List<Producto> productos) {

        if (productos == null) return;

        File archivo = new File(archivoTexto);
        BufferedWriter bw = null;

        try {
            bw = new BufferedWriter(new FileWriter(archivo, false)); // overwrite
            for (Producto p : productos) {
                String linea = p.getId() + ";" +
                               p.getNombre() + ";" +
                               p.getPrecio() + ";" +
                               p.getIva();
                bw.write(linea);
                bw.newLine();
            }
            bw.flush(); // limpiar buffer antes de cerrar
        } catch (IOException e) {
            System.out.println("Error al guardar archivo de texto: " + e.getMessage());
        } finally {
            if (bw != null) {
                try {
                    bw.close();
                } catch (IOException e) {
                }
            }
        }
    }

    // =========================
    // BINARIO (.dat)
    // =========================

    public List<Producto> leerDesdeBinario() {
        List<Producto> lista = new ArrayList<>();
        File archivo = new File(archivoBinario);
        if (!archivo.exists()) {
            return lista;
        }

        ObjectInputStream ois = null;

        try {
            FileInputStream fis = new FileInputStream(archivo);
            ois = new ObjectInputStream(fis);
            Object obj = ois.readObject();
            if (obj instanceof List) {
                lista = (List<Producto>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al leer archivo binario: " + e.getMessage());
        } finally {
            if (ois != null) {
                try {
                    ois.close();
                } catch (IOException e) {
                }
            }
        }

        return lista;
    }

    public void guardarTodosEnBinario(List<Producto> productos) {

        if (productos == null) return;

        File archivo = new File(archivoBinario);
        ObjectOutputStream oos = null;

        try {
            FileOutputStream fos = new FileOutputStream(archivo);
            oos = new ObjectOutputStream(fos);
            oos.writeObject(productos);
            oos.flush();
        } catch (IOException e) {
            System.out.println("Error al guardar archivo binario: " + e.getMessage());
        } finally {
            if (oos != null) {
                try {
                    oos.close();
                } catch (IOException e) {
                }
            }
        }
    }
}
