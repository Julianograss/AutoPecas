package dao;

import conexao.ConexaoFabrica;
import model.Comissao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComissaoDAO {

    public List<Comissao> listarPorVendedor(int idVendedor) {
        List<Comissao> lista = new ArrayList<>();
        String sql = "SELECT c.*, u.nome AS nome_vendedor FROM comissoes c JOIN usuarios u ON u.ID = c.id_vendedor WHERE c.id_vendedor = ? ORDER BY c.data DESC";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idVendedor);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Comissao c = mapear(rs);
                c.setNomeVendedor(rs.getString("nome_vendedor"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar comissões: " + e.getMessage());
        }
        return lista;
    }

    public double totalPorVendedor(int idVendedor) {
        String sql = "SELECT COALESCE(SUM(valor), 0) FROM comissoes WHERE id_vendedor = ?";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idVendedor);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Erro ao somar comissões: " + e.getMessage());
        }
        return 0;
    }

    // ADICIONADO conforme Mudanças.txt: Calcula a soma de TODAS as comissões pagas para o Dashboard do Gerente
    public double totalComissoes() {
        String sql = "SELECT COALESCE(SUM(valor), 0) FROM comissoes";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar total de comissões: " + e.getMessage());
        }
        return 0;
    }

    private Comissao mapear(ResultSet rs) throws SQLException {
        Comissao c = new Comissao();
        c.setId(rs.getInt("ID"));
        c.setValor(rs.getDouble("valor"));
        c.setIdVendedor(rs.getInt("id_vendedor"));
        c.setIdVenda(rs.getInt("id_venda"));
        Timestamp t = rs.getTimestamp("data");
        if (t != null) c.setData(new java.util.Date(t.getTime()));
        return c;
    }
}