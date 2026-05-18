package dao;
 
import conexao.ConexaoFabrica;
import model.Usuario;
 
import java.sql.*;
 
public class UsuarioDAO {

    public Usuario autenticar(String login, String senha) {
        String sql = "SELECT * FROM usuarios WHERE login = ? AND senha = ?";
 
        try (Connection conn = ConexaoFabrica.obterConexao();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
 
            stmt.setString(1, login);
            stmt.setString(2, senha);
 
            ResultSet rs = stmt.executeQuery();
 
            if (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setLogin(rs.getString("login"));
                u.setSenha(rs.getString("senha"));
                u.setPerfil(rs.getString("perfil"));
                return u;
            }
 
        } catch (SQLException e) {
            System.err.println("Erro ao autenticar: " + e.getMessage());
        }
 
        return null;
    }
 
    public void salvar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (login, senha, perfil) VALUES (?, ?, ?)";
 
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
 
            stmt.setString(1, usuario.getLogin());
            stmt.setString(2, usuario.getSenha());
            stmt.setString(3, usuario.getPerfil());
            stmt.execute();
            System.out.println("Usuário salvo com sucesso!");
 
        } catch (SQLException e) {
            System.err.println("Erro ao salvar usuário: " + e.getMessage());
        }
    }

    public String checar(String login){
        String sql = "SELECT perfil FROM usuarios WHERE login = ?";
 
        try (Connection conn = ConexaoFabrica.obterConexao();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
                
            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();
 
            if (rs.next()) {
                String retorno = rs.getString("perfil");
                return retorno;
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao checar: " + e.getMessage());
        }
        return null;
    }
}
 
