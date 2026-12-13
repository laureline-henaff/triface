import java.sql.DriverManager;
import java.sql.SQLException;

public class CheckJdbc {
    public static void main(String[] args) throws SQLException {
        try (var connection = DriverManager.getConnection(
                System.getenv("JDBC_URL"),
                System.getenv("JDBC_USER"),
                System.getenv("JDBC_PASSWORD"));
             var statements = connection.createStatement()) {
            statements.executeUpdate("CREATE TEMPORARY TABLE Matieres ("
                    + "CodeMatiere VARCHAR(5) PRIMARY KEY, LibelleMatiere VARCHAR(255))");
            statements.executeUpdate("INSERT INTO Matieres VALUES ('MATH', 'Mathématiques')");

            try (var query = connection.prepareStatement(
                    "SELECT LibelleMatiere FROM Matieres WHERE CodeMatiere LIKE ? ORDER BY CodeMatiere")) {
                query.setString(1, "MAT%");
                try (var rows = query.executeQuery()) {
                    if (!rows.next() || !"Mathématiques".equals(rows.getString("LibelleMatiere"))) {
                        throw new SQLException("La lecture de la matière de test a échoué");
                    }
                }
            }

            System.out.printf("Java %s, %s et MySQL %s vérifiés%n",
                    System.getProperty("java.version"),
                    connection.getMetaData().getDriverVersion(),
                    connection.getMetaData().getDatabaseProductVersion());
        }
    }
}
