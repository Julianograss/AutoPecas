package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoFabrica {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/AutoPecas";
    private static final String USUARIO = "juliano";
    private static final String SENHA = "Ja27vm750016";

    public static Connection obterConexao() {
        try {
            return DriverManager.getConnection(URL, USUARIO, SENHA);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados: " + e.getMessage());
        }
    }
}