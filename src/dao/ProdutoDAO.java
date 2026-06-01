package dao;

import conexao.ConexaoFabrica;
import model.Produto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {
    public void salvar(Produto produto) {
        produto.setPrecoVenda(produto.getPrecoCompra()*1.40);
        String sql = "INSERT INTO produtos (codigo, nome, montadora, preco_compra, preco_venda, qtd_estoque) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, produto.getCodigo());
            stmt.setString(2, produto.getNome());
            stmt.setString(3, produto.getMontadora());
            stmt.setDouble(4, produto.getPrecoCompra());
            stmt.setDouble(5, produto.getPrecoVenda());
            stmt.setInt(6, produto.getQtdEstoque());
            stmt.execute();
            System.out.println("Produto salvo com sucesso!");
        } catch (SQLException e) {
            System.err.println("Erro ao salvar produto: " + e.getMessage());
        }
    }

    public void atualizar(Produto produto) {
        produto.setPrecoVenda(produto.getPrecoCompra()*1.40);
        String sql = "UPDATE produtos SET codigo=?, nome=?, montadora=?, preco_compra=?, preco_venda=?, qtd_estoque=? WHERE ID=?";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, produto.getCodigo());
            stmt.setString(2, produto.getNome());
            stmt.setString(3, produto.getMontadora());
            stmt.setDouble(4, produto.getPrecoCompra());
            stmt.setDouble(5, produto.getPrecoVenda());
            stmt.setInt(6, produto.getQtdEstoque());
            stmt.setInt(7, produto.getId());
            stmt.executeUpdate();
            System.out.println("Produto updated com sucesso!");
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
        }
    }

    public void adicionarEstoque(int idProduto, int quantidade) {
        String sql = "UPDATE produtos SET qtdEstoque = qtdEstoque + ? WHERE id = ?";

        try (Connection conn = ConexaoFabrica.obterConexao();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantidade);
            stmt.setInt(2, idProduto);

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM produtos WHERE id = ?";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao excluir produto: " + e.getMessage());
        }
    }

    public List<Produto> listar() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos ORDER BY nome";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos: " + e.getMessage());
        }
        return lista;
    }

    public Produto buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM produtos WHERE codigo = ?";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto: " + e.getMessage());
        }
        return null;
    }

    public List<Produto> buscarPorNome(String termo) {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos WHERE nome LIKE ? OR codigo LIKE ? ORDER BY nome";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + termo + "%");
            stmt.setString(2, "%" + termo + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produtos: " + e.getMessage());
        }
        return lista;
    }

    public void baixarEstoque(int idProduto, int quantidade) {
        String sql = "UPDATE produtos SET qtd_estoque = qtd_estoque - ? WHERE ID = ? AND qtd_estoque >= ?";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantidade);
            stmt.setInt(2, idProduto);
            stmt.setInt(3, quantidade);
            int linhas = stmt.executeUpdate();
            if (linhas == 0) System.err.println("Estoque insuficiente para produto ID: " + idProduto);
        } catch (SQLException e) {
            System.err.println("Erro ao baixar estoque: " + e.getMessage());
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("ID"));
        p.setCodigo(rs.getString("codigo"));
        p.setNome(rs.getString("nome"));
        p.setPrecoCompra(rs.getDouble("preco_compra"));
        p.setMontadora(rs.getString("montadora"));
        p.setPrecoVenda(rs.getDouble("preco_venda"));
        p.setQtdEstoque(rs.getInt("qtd_estoque"));
        return p;
    }
}