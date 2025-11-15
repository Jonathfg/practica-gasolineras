import java.sql.*;

public class Consultas {

    static String DB_URL = "jdbc:postgresql://localhost:5432/gasolineras";
    static String DB_USER = "alumno";
    static String DB_PASS = "alumno123";

    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("=== CONSULTAS REQUERIDAS ===\n");

            consulta1(conn);
            consulta2(conn);
            consulta3(conn);
            consulta4(conn);
            consulta5(conn);

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void consulta1(Connection conn) throws SQLException {
        System.out.println("1. Empresa con más estaciones terrestres:");
        String sql = "SELECT e.nombre, COUNT(*) as total FROM empresa e " +
                "JOIN estacion est ON e.id = est.id_empresa " +
                "WHERE est.tipo = 'TERRESTRE' " +
                "GROUP BY e.nombre " +
                "ORDER BY total DESC LIMIT 1";
        ejecutar(conn, sql);
    }

    static void consulta2(Connection conn) throws SQLException {
        System.out.println("\n2. Empresa con más estaciones marítimas:");
        String sql = "SELECT e.nombre, COUNT(*) as total FROM empresa e " +
                "JOIN estacion est ON e.id = est.id_empresa " +
                "WHERE est.tipo = 'MARITIMA' " +
                "GROUP BY e.nombre " +
                "ORDER BY total DESC LIMIT 1";
        ejecutar(conn, sql);
    }

    static void consulta3(Connection conn) throws SQLException {
        System.out.println("\n3. Gasolina 95 E5 más barata en Madrid:");
        String sql = "SELECT est.direccion, est.localidad, emp.nombre, est.margen, p.precio " +
                "FROM estacion est " +
                "JOIN empresa emp ON est.id_empresa = emp.id " +
                "JOIN precio p ON est.id = p.id_estacion " +
                "JOIN municipio m ON est.id_municipio = m.id " +
                "JOIN provincia prov ON m.id_provincia = prov.id " +
                "WHERE p.combustible = 'Gasolina 95 E5' " +
                "AND prov.nombre = 'MADRID' " +
                "ORDER BY p.precio ASC LIMIT 1";
        ejecutar(conn, sql);
    }

    static void consulta4(Connection conn) throws SQLException {
        System.out.println("\n4. Gasóleo A más barato cerca de Albacete (localidad):");
        String sql = "SELECT est.direccion, est.localidad, emp.nombre, est.margen, p.precio " +
                "FROM estacion est " +
                "JOIN empresa emp ON est.id_empresa = emp.id " +
                "JOIN precio p ON est.id = p.id_estacion " +
                "WHERE p.combustible = 'Gasóleo A' " +
                "AND est.localidad ILIKE '%ALBACETE%' " +
                "ORDER BY p.precio ASC LIMIT 1";
        ejecutar(conn, sql);
    }


    static void consulta5(Connection conn) throws SQLException {
        System.out.println("\n5. Provincia con Gasolina 95 E5 más cara (marítima):");
        String sql = "SELECT prov.nombre, MAX(p.precio) as precio_max " +
                "FROM estacion est " +
                "JOIN precio p ON est.id = p.id_estacion " +
                "JOIN municipio m ON est.id_municipio = m.id " +
                "JOIN provincia prov ON m.id_provincia = prov.id " +
                "WHERE p.combustible = 'Gasolina 95 E5' " +
                "AND est.tipo = 'MARITIMA' " +
                "GROUP BY prov.nombre " +
                "ORDER BY precio_max DESC LIMIT 1";
        ejecutar(conn, sql);
    }

    static void ejecutar(Connection conn, String sql) throws SQLException {
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        ResultSetMetaData md = rs.getMetaData();

        boolean hasResults = false;
        while (rs.next()) {
            hasResults = true;
            for (int i = 1; i <= md.getColumnCount(); i++) {
                System.out.println("  " + md.getColumnName(i) + ": " + rs.getString(i));
            }
        }

        if (!hasResults) {
            System.out.println("  (Sin resultados)");
        }
    }
}