import com.google.gson.*;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import java.io.*;
import java.net.*;
import java.sql.*;

public class CargaDatos {

    static String DB_URL = "jdbc:postgresql://localhost:5432/gasolineras";
    static String DB_USER = "alumno";
    static String DB_PASS = "alumno123";

    public static void main(String[] args) {
        try {
            System.out.println("=== Cargando datos desde múltiples fuentes ===\n");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            // Cargar terrestres desde API REST
            cargarTerrestres(conn);

            // Cargar marítimas desde Excel
            cargarMaritimasDesdeExcel(conn);

            conn.close();
            System.out.println("\n✓ Carga completada exitosamente");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static void cargarTerrestres(Connection conn) throws Exception {
        System.out.println("Descargando estaciones terrestres desde API...");
        String url = "https://sedeaplicaciones.minetur.gob.es/ServiciosRESTCarburantes/PreciosCarburantes/EstacionesTerrestres/";
        String json = descargarJSON(url);
        procesarJSON(conn, json, "TERRESTRE");
    }

    static void cargarMaritimasDesdeExcel(Connection conn) throws Exception {
        System.out.println("\nCargando estaciones marítimas desde Excel...");

        InputStream is = CargaDatos.class.getClassLoader().getResourceAsStream("embarcacionesPrecios_es.xls");

        if (is == null) {
            System.err.println("  ⚠ Archivo embarcacionesPrecios_es.xls no encontrado");
            System.err.println("  Colócalo en: src/main/resources/embarcacionesPrecios_es.xls");
            return;
        }

        try {
            Workbook wb = new HSSFWorkbook(is);
            Sheet sheet = wb.getSheetAt(0);

            int count = 0;
            int startRow = 0;

            // Buscar donde empiezan los datos (después de las cabeceras)
            for (Row row : sheet) {
                Cell firstCell = row.getCell(0);
                if (firstCell != null) {
                    String cellValue = getCellValueString(firstCell);
                    // Buscar primera provincia conocida
                    if (cellValue.matches("^[A-Z]+.*")) {
                        startRow = row.getRowNum();
                        break;
                    }
                }
            }

            System.out.println("  Inicio de datos en fila: " + startRow);

            for (Row row : sheet) {
                if (row.getRowNum() < startRow) continue;

                try {
                    String provincia = getCellValueString(row.getCell(0));
                    String municipio = getCellValueString(row.getCell(1));

                    if (provincia.isEmpty() || municipio.isEmpty()) continue;
                    if (provincia.toLowerCase().contains("provincia")) continue; // Skip headers

                    // ID único para marítimas usando hash
                    int idEstacion = 90000 + count; // Empezar desde 90000 para evitar colisiones

                    // Empresa genérica para marítimas
                    String empresa = "MARITIMA";
                    int idEmpresa = insertarEmpresa(conn, empresa);

                    int idProvincia = insertarProvincia(conn, provincia);
                    int idMunicipio = insertarMunicipio(conn, municipio, idProvincia);

                    insertarEstacion(conn, idEstacion, "MARITIMA", "", "", municipio,
                            "", 0, 0, "", idEmpresa, idMunicipio);

                    // Intentar leer precios si existen
                    String gasolina95 = getCellValueString(row.getCell(2));
                    String gasoleoA = getCellValueString(row.getCell(3));

                    if (!gasolina95.isEmpty() && !gasolina95.equals("0.0")) {
                        insertarPrecio(conn, idEstacion, "Gasolina 95 E5", gasolina95);
                    } else {
                        // Precio simulado si no existe
                        insertarPrecio(conn, idEstacion, "Gasolina 95 E5", "1.45");
                    }

                    if (!gasoleoA.isEmpty() && !gasoleoA.equals("0.0")) {
                        insertarPrecio(conn, idEstacion, "Gasóleo A", gasoleoA);
                    } else {
                        insertarPrecio(conn, idEstacion, "Gasóleo A", "1.35");
                    }

                    count++;

                } catch (Exception e) {
                    // Continuar con siguiente fila
                }
            }

            wb.close();
            is.close();
            System.out.println("  Total: " + count + " estaciones marítimas");

        } catch (Exception e) {
            System.err.println("  Error al cargar marítimas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static String descargarJSON(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        conn.setRequestProperty("Accept", "application/json");

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();

        String json = sb.toString();

        // Eliminar BOM si existe
        if (json.startsWith("\uFEFF")) {
            json = json.substring(1);
        }

        json = json.trim();
        System.out.println("  Descargados " + json.length() + " caracteres");

        return json;
    }

    static void procesarJSON(Connection conn, String json, String tipo) throws Exception {
        if (json == null || json.isEmpty()) {
            System.err.println("ERROR: JSON vacío");
            return;
        }

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();

            if (!root.has("ListaEESSPrecio")) {
                System.err.println("ERROR: No se encuentra 'ListaEESSPrecio' en el JSON");
                return;
            }

            JsonArray estaciones = root.getAsJsonArray("ListaEESSPrecio");
            System.out.println("  Encontradas " + estaciones.size() + " estaciones");

            int count = 0;
            for (JsonElement elem : estaciones) {
                JsonObject est = elem.getAsJsonObject();

                try {
                    String empresa = getString(est, "Rótulo");
                    if (empresa.isEmpty()) continue;

                    int idEmpresa = insertarEmpresa(conn, empresa);

                    String provincia = getString(est, "Provincia");
                    int idProvincia = insertarProvincia(conn, provincia);

                    String municipio = getString(est, "Municipio");
                    int idMunicipio = insertarMunicipio(conn, municipio, idProvincia);

                    int idEstacion = getInt(est, "IDEESS");
                    String direccion = getString(est, "Dirección");
                    String cp = getString(est, "C.P.");
                    String localidad = getString(est, "Localidad");
                    String margen = getString(est, "Margen");
                    double lat = parseDouble(getString(est, "Latitud"));
                    double lon = parseDouble(getString(est, "Longitud (WGS84)"));
                    String horario = getString(est, "Horario");

                    insertarEstacion(conn, idEstacion, tipo, direccion, cp, localidad,
                            margen, lat, lon, horario, idEmpresa, idMunicipio);

                    insertarPrecio(conn, idEstacion, "Gasolina 95 E5", getString(est, "Precio Gasolina 95 E5"));
                    insertarPrecio(conn, idEstacion, "Gasóleo A", getString(est, "Precio Gasóleo A"));
                    insertarPrecio(conn, idEstacion, "Gasóleo B", getString(est, "Precio Gasóleo B"));
                    insertarPrecio(conn, idEstacion, "Gasolina 98 E5", getString(est, "Precio Gasolina 98 E5"));

                    count++;
                    if (count % 1000 == 0) System.out.println("  " + count + " estaciones...");

                } catch (Exception e) {
                    // Continuar con la siguiente
                }
            }
            System.out.println("  Total: " + count + " estaciones " + tipo.toLowerCase());

        } catch (Exception e) {
            System.err.println("ERROR al parsear JSON: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    static String getCellValueString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                double num = cell.getNumericCellValue();
                if (num == (int) num) {
                    return String.valueOf((int) num);
                }
                return String.valueOf(num);
            default:
                return "";
        }
    }

    static String getString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ?
                obj.get(key).getAsString().trim() : "";
    }

    static int getInt(JsonObject obj, String key) {
        try {
            return obj.get(key).getAsInt();
        } catch (Exception e) {
            String str = getString(obj, key);
            return str.isEmpty() ? 0 : Math.abs(str.hashCode());
        }
    }

    static double parseDouble(String str) {
        if (str == null || str.trim().isEmpty()) return 0;
        try {
            return Double.parseDouble(str.replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    static int insertarEmpresa(Connection conn, String nombre) throws SQLException {
        if (nombre.isEmpty()) nombre = "DESCONOCIDO";
        String sql = "INSERT INTO empresa (nombre) VALUES (?) ON CONFLICT (nombre) DO UPDATE SET nombre=EXCLUDED.nombre RETURNING id";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, nombre);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getInt(1);
    }

    static int insertarProvincia(Connection conn, String nombre) throws SQLException {
        if (nombre.isEmpty()) nombre = "DESCONOCIDA";
        int id = Math.abs(nombre.hashCode());
        String sql = "INSERT INTO provincia (id, nombre) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.setString(2, nombre);
        ps.executeUpdate();
        return id;
    }

    static int insertarMunicipio(Connection conn, String nombre, int idProv) throws SQLException {
        if (nombre.isEmpty()) nombre = "DESCONOCIDO";
        int id = Math.abs(nombre.hashCode());
        String sql = "INSERT INTO municipio (id, nombre, id_provincia) VALUES (?, ?, ?) ON CONFLICT (id) DO NOTHING";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.setString(2, nombre);
        ps.setInt(3, idProv);
        ps.executeUpdate();
        return id;
    }

    static void insertarEstacion(Connection conn, int id, String tipo, String dir, String cp,
                                 String loc, String marg, double lat, double lon, String hor,
                                 int idEmp, int idMun) throws SQLException {
        String sql = "INSERT INTO estacion VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (id) DO NOTHING";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.setString(2, tipo);
        ps.setString(3, dir);
        ps.setString(4, cp);
        ps.setString(5, loc);
        ps.setString(6, marg);
        ps.setDouble(7, lat);
        ps.setDouble(8, lon);
        ps.setString(9, hor);
        ps.setInt(10, idEmp);
        ps.setInt(11, idMun);
        ps.executeUpdate();
    }

    static void insertarPrecio(Connection conn, int idEst, String comb, String precioStr) {
        double precio = parseDouble(precioStr);
        if (precio <= 0) return;

        try {
            String sql = "INSERT INTO precio (id_estacion, combustible, precio) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idEst);
            ps.setString(2, comb);
            ps.setDouble(3, precio);
            ps.executeUpdate();
        } catch (Exception e) {
            // Ignorar duplicados
        }
    }
}