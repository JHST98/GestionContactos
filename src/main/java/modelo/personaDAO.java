package modelo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: lectura y escritura en CSV y JSON (datosContactos.csv / datosContactos.json).
 * Métodos synchronized para evitar escrituras concurrentes.
 */
public class personaDAO {

    private final File archivoCsv;
    private final File archivoJson;
    private final Gson gson;

    public personaDAO() {
        this.archivoCsv = new File("datosContactos.csv");
        this.archivoJson = new File("datosContactos.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Guarda la lista completa de contactos en CSV (reescribe el archivo).
     */
    public synchronized void guardarContactos(List<persona> contactos) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoCsv))) {
            for (persona p : contactos) {
                bw.write(p.toString()); // ya usa ';' como separador
                bw.newLine();
            }
            bw.flush();
        }
    }

    /**
     * Carga contactos desde CSV; si no existe, devuelve lista vacía.
     */
    public List<persona> cargarContactos() throws IOException {
        List<persona> lista = new ArrayList<>();
        if (!archivoCsv.exists()) return lista;

        try (BufferedReader br = new BufferedReader(new FileReader(archivoCsv))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] s = linea.split(";");
                if (s.length >= 5) {
                    String nombre = s[0];
                    String telefono = s[1];
                    String email = s[2];
                    String categoria = s[3];
                    boolean favorito = Boolean.parseBoolean(s[4]);
                    lista.add(new persona(nombre, telefono, email, categoria, favorito));
                }
            }
        }
        return lista;
    }

    /**
     * Guarda la lista de contactos en JSON (archivo pretty).
     */
    public synchronized void guardarContactosJson(List<persona> contactos) throws IOException {
        try (Writer writer = new FileWriter(archivoJson)) {
            gson.toJson(contactos, writer);
            writer.flush();
        }
    }

    /**
     * Carga contactos desde un archivo JSON seleccionado por el usuario.
     * Devuelve la lista leída (no modifica los archivos por sí mismo).
     */
    public List<persona> cargarContactosDesdeJson(File jsonFile) throws IOException {
        List<persona> lista = new ArrayList<>();
        if (jsonFile == null || !jsonFile.exists()) return lista;

        try (Reader reader = new FileReader(jsonFile)) {
            Type tipoLista = new TypeToken<List<persona>>() {}.getType();
            List<persona> leidos = gson.fromJson(reader, tipoLista);
            if (leidos != null) lista.addAll(leidos);
        }
        return lista;
    }

    /**
     * Elimina el archivo de persistencia CSV (si existe).
     */
    public synchronized boolean eliminarArchivoCsv() {
        if (archivoCsv.exists()) {
            return archivoCsv.delete();
        }
        return false;
    }

    /**
     * Elimina el archivo JSON local (si existe).
     */
    public synchronized boolean eliminarArchivoJson() {
        if (archivoJson.exists()) {
            return archivoJson.delete();
        }
        return false;
    }
}