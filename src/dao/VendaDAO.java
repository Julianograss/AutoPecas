package dao;

import conexao.ConexaoFabrica;
import model.ItemVenda;
import model.Venda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    public int registrar(Venda venda, List<ItemVenda> itens) {
        String sqlVenda = "INSERT INTO venda (forma_pagamento, valor_total, desconto, valor_final, status, data_venda, id_vendedor) VALUES (?, ?, ?, ?, ?, NOW(), ?)";
        String sqlItem  = "INSERT INTO itens_venda (qtd, preco_unitario, subtotal, id_venda, id_produto) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexaoFabrica.obterConexao();
            conn.setAutoCommit(false);

            PreparedStatement stmtVenda = conn.prepareStatement(sqlVenda, Statement.RETURN_GENERATED_KEYS);
            stmtVenda.setString(1, venda.getFormaPagamento() != null ? venda.getFormaPagamento() : "");
            stmtVenda.setDouble(2, venda.getValorTotal());
            stmtVenda.setDouble(3, venda.getDesconto());
            stmtVenda.setDouble(4, venda.getValorFinal());
            stmtVenda.setString(5, "prevenda");
            stmtVenda.setInt(6, venda.getIdVendedor());
            stmtVenda.execute();

            ResultSet keys = stmtVenda.getGeneratedKeys();
            if (!keys.next()) throw new RuntimeException("ID da venda não gerado.");
            int idVenda = keys.getInt(1);

            PreparedStatement stmtItem = conn.prepareStatement(sqlItem);
            for (ItemVenda item : itens) {
                stmtItem.setInt(1, item.getQtd());
                stmtItem.setDouble(2, item.getPrecoUnitario());
                stmtItem.setDouble(3, item.getSubtotal());
                stmtItem.setInt(4, idVenda);
                stmtItem.setInt(5, item.getIdProduto());
                stmtItem.addBatch();
            }
            stmtItem.executeBatch();
            conn.commit();
            System.out.println("Pré-venda #" + idVenda + " registrada.");
            return idVenda;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Erro ao registrar venda: " + e.getMessage());
            return -1;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
    }

    public boolean finalizar(int idVenda, String formaPagamento, int idCaixa) {
        Connection conn = null;
        try {
            conn = ConexaoFabrica.obterConexao();
            conn.setAutoCommit(false);

            PreparedStatement stmtBusca = conn.prepareStatement("SELECT * FROM venda WHERE ID = ?");
            stmtBusca.setInt(1, idVenda);
            ResultSet rsVenda = stmtBusca.executeQuery();
            if (!rsVenda.next()) throw new RuntimeException("Venda não encontrada.");
            double valorTotal = rsVenda.getDouble("valor_total");
            int    idVendedor = rsVenda.getInt("id_vendedor");

            double desconto = 0;
            if ("pix".equalsIgnoreCase(formaPagamento) || "dinheiro".equalsIgnoreCase(formaPagamento)) {
                desconto = Math.round(valorTotal * 0.10 * 100.0) / 100.0;
            }
            double valorFinal = Math.round((valorTotal - desconto) * 100.0) / 100.0;

            String sqlUpdate = "UPDATE venda SET forma_pagamento=?, desconto=?, valor_final=?, status='finalizada', data_finalizacao=NOW(), id_caixa=? WHERE ID=?";
            PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
            stmtUpdate.setString(1, formaPagamento);
            stmtUpdate.setDouble(2, desconto);
            stmtUpdate.setDouble(3, valorFinal);
            stmtUpdate.setInt(4, idCaixa);
            stmtUpdate.setInt(5, idVenda);
            stmtUpdate.executeUpdate();

            PreparedStatement stmtItens = conn.prepareStatement("SELECT * FROM itens_venda WHERE id_venda = ?");
            stmtItens.setInt(1, idVenda);
            ResultSet rsItens = stmtItens.executeQuery();
            PreparedStatement stmtEstoque = conn.prepareStatement(
                "UPDATE produtos SET qtd_estoque = qtd_estoque - ? WHERE ID = ? AND qtd_estoque >= ?");
            while (rsItens.next()) {
                int qtd       = rsItens.getInt("qtd");
                int idProduto = rsItens.getInt("id_produto");
                stmtEstoque.setInt(1, qtd);
                stmtEstoque.setInt(2, idProduto);
                stmtEstoque.setInt(3, qtd);
                stmtEstoque.addBatch();
            }
            stmtEstoque.executeBatch();

            double comissao = Math.round(valorFinal * 0.01 * 100.0) / 100.0;
            PreparedStatement stmtComissao = conn.prepareStatement(
                "INSERT INTO comissoes (valor, data, id_vendedor, id_venda) VALUES (?, NOW(), ?, ?)");
            stmtComissao.setDouble(1, comissao);
            stmtComissao.setInt(2, idVendedor);
            stmtComissao.setInt(3, idVenda);
            stmtComissao.execute();

            conn.commit();
            System.out.println("Venda #" + idVenda + " finalizada. Comissão: R$ " + comissao);
            return true;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("Erro ao finalizar venda: " + e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }
    }

    public List<Venda> listarPreVendas() {
        List<Venda> lista = new ArrayList<>();
        String sql = "SELECT v.*, u.nome AS nome_vendedor FROM venda v JOIN usuarios u ON u.ID = v.id_vendedor WHERE v.status = 'prevenda' ORDER BY v.data_venda";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Venda v = mapear(rs);
                v.setNomeVendedor(rs.getString("nome_vendedor"));
                lista.add(v);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar pré-vendas: " + e.getMessage());
        }
        return lista;
    }

    public List<Object[]> relatorioVendedores() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT u.nome, COUNT(v.ID) AS total_vendas, SUM(v.valor_final) AS faturamento, SUM(c.valor) AS comissoes " +
                     "FROM venda v JOIN usuarios u ON u.ID = v.id_vendedor JOIN comissoes c ON c.id_venda = v.ID " +
                     "WHERE v.status = 'finalizada' AND u.perfil = 'vendedor' GROUP BY u.ID, u.nome";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("nome"),
                    rs.getInt("total_vendas"),
                    rs.getDouble("faturamento"),
                    rs.getDouble("comissoes")
                });
            }
        } catch (SQLException e) {
            System.err.println("Erro ao gerar relatório: " + e.getMessage());
        }
        return lista;
    }

    public int totalVendasFinalizadas() {
        String sql = "SELECT COUNT(*) FROM venda WHERE status='finalizada'";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erro ao contar vendas: " + e.getMessage());
        }
        return 0;
    }

    public double faturamentoTotal() {
        String sql = "SELECT COALESCE(SUM(valor_final), 0) FROM venda WHERE status = 'finalizada'";
        try (Connection conn = ConexaoFabrica.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Erro ao buscar faturamento: " + e.getMessage());
        }
        return 0;
    }

    private Venda mapear(ResultSet rs) throws SQLException {
        Venda v = new Venda();
        v.setId(rs.getInt("ID"));
        v.setFormaPagamento(rs.getString("forma_pagamento"));
        v.setValorTotal(rs.getDouble("valor_total"));
        v.setDesconto(rs.getDouble("desconto"));
        v.setValorFinal(rs.getDouble("valor_final"));
        v.setStatus(rs.getString("status"));
        v.setIdVendedor(rs.getInt("id_vendedor"));
        v.setIdCaixa(rs.getInt("id_caixa"));
        Timestamp tv = rs.getTimestamp("data_venda");
        if (tv != null) v.setDataVenda(new java.util.Date(tv.getTime()));
        return v;
    }
}