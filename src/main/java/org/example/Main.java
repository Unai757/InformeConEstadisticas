package org.example;

import java.sql.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("--------------------------------------------------------");
        System.out.println("PrimerA consulta: TOP 5 ciclistas con mejor rendimiento");
        String sql = "SELECT CICLISTA.NOMBRE as ciclista_nombre, CICLISTA.NACIONALIDAD AS nacionalidad, " +
                "EQUIPO.NOMBRE as equipo_nombre, SUM(PARTICIPACION.PUNTOS) as suma, AVG(PARTICIPACION.PUNTOS) as promedio,COUNT(PARTICIPACION.NUMERO_ETAPA) as cuenta  " +
                "FROM CICLISTA JOIN EQUIPO USING (ID_EQUIPO) JOIN PARTICIPACION USING(ID_CICLISTA)  " + "GROUP BY CICLISTA.NOMBRE,CICLISTA.NACIONALIDAD,EQUIPO.NOMBRE " + "" +
                "ORDER BY SUM(PARTICIPACION.PUNTOS) DESC, AVG(PARTICIPACION.PUNTOS) DESC " + "FETCH FIRST 5 ROWS ONLY";

        try (Connection conn = DriverManager.getConnection(DBConfig.getUrl(), DBConfig.getUser(), DBConfig.getPassword());
             //Ponemos aqui el preparedstatement y resultset en el try with resources para que se cierren automaticamente//

             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String nombre = rs.getString("ciclista_nombre");
                String nacionalidad = rs.getString("nacionalidad");
                String equipoNombre = rs.getString("equipo_nombre");
                int suma = rs.getInt("suma");
                double promedio = rs.getDouble("promedio");
                int cuenta = rs.getInt("cuenta");
                System.out.println(nombre + " - " + nacionalidad + " - " + equipoNombre + " - " + suma + " - " + promedio + " - " + cuenta);

            }
            rs.close();
            stmt.close();
            System.out.println("--------------------------------------------------------");
            System.out.println("Segunda consulta: Comparativa de equipos");
            String sql2="SELECT EQUIPO.NOMBRE as nombre, EQUIPO.PAIS as pais, COUNT(DISTINCT ID_CICLISTA) AS cuentaCiclista, SUM(PARTICIPACION.PUNTOS) as sumaPuntos, ROUND(AVG(CICLISTA.EDAD), 2) as promedio," +
                    "(SELECT CICLISTA.NOMBRE FROM CICLISTA JOIN PARTICIPACION USING(ID_CICLISTA) " +
                    "WHERE CICLISTA.ID_EQUIPO=ID_EQUIPO " +
                    "GROUP BY CICLISTA.NOMBRE " +
                    "ORDER BY SUM(PARTICIPACION.PUNTOS) DESC " +
                    "FETCH FIRST 1 ROW ONLY) AS MEJOR_CICLISTA "+
                    " FROM EQUIPO JOIN CICLISTA USING (ID_EQUIPO) JOIN PARTICIPACION USING (ID_CICLISTA) " +
                    "GROUP BY EQUIPO.NOMBRE,EQUIPO.PAIS "+
                    "ORDER BY SUM(PARTICIPACION.PUNTOS) DESC";
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(sql2);
            while (rs2.next()) {
                String equipoNombre = rs2.getString("nombre");
                String pais = rs2.getString("pais");
                int cuentaCiclista = rs2.getInt("cuentaCiclista");
                int sumaPuntos = rs2.getInt("sumaPuntos");
                double promedio = rs2.getDouble("promedio");
                String mejorCiclista = rs2.getString("MEJOR_CICLISTA");
                System.out.println(equipoNombre+ " - "+pais + " - "+ cuentaCiclista+ " - " + sumaPuntos + " - " + promedio + " - " + mejorCiclista);

            }


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
