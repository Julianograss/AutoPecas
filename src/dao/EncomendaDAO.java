package dao;

import conexao.ConexaoFabrica;
import model.Encomenda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EncomendaDAO {

    public void salvar(Encomenda encomenda) {
        // CORRIGIDO: `data-atualizacao` alterado para data_atualizacao
        String sql = "INSERT INTO encomendas (status, observacao, data_solicitacao, qtd, data_atualizacao, id_produto, id_solicitante) VALUES ('pendente', ?, NOW(), ?, NOW(), ?, ?)";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, encomenda.getObservacao());
            stmt.setInt(2, encomenda.getQtd());
            stmt.setInt(3, encomenda.getIdProduto());
            stmt.setInt(4, encomenda.getIdSolicitante());
            stmt.execute();
            System.out.println("Encomenda salva!");
        } catch (SQLException e) {
            System.err.println("Erro ao salvar encomenda: " + e.getMessage());
        }
    }

    public void atualizarStatus(int id, String novoStatus) {
        // CORRIGIDO: `data-atualizacao` alterado para data_atualizacao
        String sql = "UPDATE encomendas SET status = ?, data_atualizacao = NOW() WHERE ID = ?";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar status: " + e.getMessage());
        }
    }

    public List<Encomenda> listar() {
        List<Encomenda> lista = new ArrayList<>();
        String sql = "SELECT e.*, p.nome AS nome_produto FROM encomendas e JOIN produtos p ON p.ID = e.id_produto ORDER BY e.data_solicitacao DESC";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Encomenda e = mapear(rs);
                e.setNomeProduto(rs.getString("nome_produto"));
                lista.add(e);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar encomendas: " + e.getMessage());
        }
        return lista;
    }

    private Encomenda mapear(ResultSet rs) throws SQLException {
        Encomenda e = new Encomenda();
        e.setId(rs.getInt("ID"));
        e.setStatus(rs.getString("status"));
        e.setObservacao(rs.getString("observacao"));
        e.setQtd(rs.getInt("qtd"));
        e.setIdProduto(rs.getInt("id_produto"));
        e.setIdSolicitante(rs.getInt("id_solicitante"));
        return e;
    }
}