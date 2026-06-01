package view;

import dao.ProdutoDAO;
import dao.VendaDAO;
import model.ItemVenda;
import model.Produto;
import model.Venda;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class TelaVendedor extends JFrame {

    private final Font fonte1 = new Font("Arial", Font.PLAIN, 16);
    private final Font fonte2 = new Font("Arial", Font.PLAIN, 13);
    private final Font fonte3 = new Font("Arial", Font.BOLD, 18);

    private JTable tabelaProdutos;
    private DefaultTableModel modelProdutos;
    private JTextField txtCodigo, txtQtd, txtBusca;
    private JLabel lblPrecoItem;

    private JTable tabelaItens;
    private DefaultTableModel modelItens;
    private JLabel lblTotal, lblValorFinal;
    private JTextField txtDesconto;
    private JComboBox<String> cmbPagamento;
    private JTabbedPane abas;

    private final List<ItemVenda> itensOrcamento = new ArrayList<>();
    private double totalOrcamento = 0.0;

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO   vendaDAO   = new VendaDAO();
    private final String nomeVendedor;
    private final int    idVendedor;

    public TelaVendedor(String nomeVendedor, int idVendedor) {
        this.nomeVendedor = nomeVendedor;
        this.idVendedor   = idVendedor;

        setTitle("Módulo de Vendas - Vendedor: " + nomeVendedor);
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(criarHeader(), BorderLayout.NORTH);

        abas = new JTabbedPane();
        abas.setFont(fonte1);
        abas.addTab("Consulta de Produtos", criarAbaProdutos());
        abas.addTab("Carrinho / Orçamento", criarAbaOrcamento());
        add(abas, BorderLayout.CENTER);

        carregarTabelaProdutos("");
        setVisible(true);
    }

    private JPanel criarHeader() {
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(40, 65, 150));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblSistema = new JLabel("Auto Peças do Tião");
        lblSistema.setFont(new Font("Arial", Font.BOLD, 24));
        lblSistema.setForeground(Color.WHITE);

        JPanel pnlDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlDireita.setOpaque(false);

        JLabel lblFuncionario = new JLabel(nomeVendedor + " | Vendedor");
        lblFuncionario.setFont(new Font("Arial", Font.PLAIN, 15));
        lblFuncionario.setForeground(Color.WHITE);

        JButton btnSair = new JButton("Sair");
        btnSair.setFocusPainted(false);
        btnSair.setBackground(new Color(192, 57, 43));
        btnSair.setForeground(Color.WHITE);
        btnSair.setFont(new Font("Arial", Font.BOLD, 13));

        btnSair.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(TelaLogin::new);
        });

        pnlDireita.add(lblFuncionario);
        pnlDireita.add(btnSair);

        pnlHeader.add(lblSistema, BorderLayout.WEST);
        pnlHeader.add(pnlDireita, BorderLayout.EAST);

        return pnlHeader;
    }

    private JPanel criarAbaProdutos() {
        JPanel pnl = new JPanel(new BorderLayout());

        JPanel pnlBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlBusca.setBorder(BorderFactory.createTitledBorder("Filtro de Busca"));

        txtBusca = new JTextField();
        txtBusca.setPreferredSize(new Dimension(200, 30));
        txtBusca.setFont(fonte2);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setFont(fonte2);
        btnBuscar.addActionListener(e -> carregarTabelaProdutos(txtBusca.getText().trim()));

        JButton btnTodos = new JButton("Ver Todos");
        btnTodos.setFont(fonte2);
        btnTodos.addActionListener(e -> {
            txtBusca.setText("");
            carregarTabelaProdutos("");
        });

        pnlBusca.add(new JLabel("Busca por Nome/Código:"));
        pnlBusca.add(txtBusca);
        pnlBusca.add(btnBuscar);
        pnlBusca.add(btnTodos);

        String[] colunas = {"ID", "Código", "Nome", "Preço Venda (R$)", "Estoque"};

        modelProdutos = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int l, int c) { return false; }
        };

        tabelaProdutos = new JTable(modelProdutos);
        tabelaProdutos.setFont(fonte2);
        tabelaProdutos.setRowHeight(26);
        tabelaProdutos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        tabelaProdutos.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabelaProdutos.getSelectedRow();
            if (linha >= 0) {
                txtCodigo.setText(modelProdutos.getValueAt(linha, 1).toString());
                lblPrecoItem.setText("R$ " + modelProdutos.getValueAt(linha, 3).toString());
            }
        });

        pnl.add(pnlBusca, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);
        pnl.add(criarPainelAdicionar(), BorderLayout.SOUTH);

        return pnl;
    }

    private JPanel criarPainelAdicionar() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        pnl.setBorder(BorderFactory.createTitledBorder("Adicionar ao Carrinho"));

        txtCodigo = new JTextField(10);
        txtCodigo.setFont(fonte1);
        txtCodigo.setEditable(false); 

        txtQtd = new JTextField("1", 5);
        txtQtd.setFont(fonte1);

        lblPrecoItem = new JLabel("R$ 0,00");
        lblPrecoItem.setFont(fonte3);
        lblPrecoItem.setForeground(new Color(30, 130, 76));

        JButton btnAdicionar = new JButton("Adicionar ao Carrinho");
        btnAdicionar.setFont(fonte1);
        btnAdicionar.setBackground(new Color(30, 130, 76));
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.addActionListener(e -> adicionarItemCarrinho());

        pnl.add(new JLabel("Código:"));
        pnl.add(txtCodigo);
        pnl.add(new JLabel("Qtd:"));
        pnl.add(txtQtd);
        pnl.add(new JLabel("Preço Un.:"));
        pnl.add(lblPrecoItem);
        pnl.add(btnAdicionar);

        return pnl;
    }

    private JPanel criarAbaOrcamento() {
        JPanel pnl = new JPanel(new BorderLayout());

        String[] colunas = {"ID Produto", "Código", "Nome", "Qtd", "Preço Un.", "Subtotal"};
        modelItens = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int l, int c) { return false; }
        };

        tabelaItens = new JTable(modelItens);
        tabelaItens.setFont(fonte2);
        tabelaItens.setRowHeight(26);

        JPanel pnlInferior = new JPanel(new GridBagLayout());
        pnlInferior.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTotal = new JLabel("Total Bruto: R$ 0,00");
        lblTotal.setFont(fonte1);
        gbc.gridx = 0; gbc.gridy = 0;
        pnlInferior.add(lblTotal, gbc);

        lblValorFinal = new JLabel("VALOR FINAL: R$ 0,00");
        lblValorFinal.setFont(fonte3);
        lblValorFinal.setForeground(new Color(150, 40, 40));
        gbc.gridx = 0; gbc.gridy = 1;
        pnlInferior.add(lblValorFinal, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        pnlInferior.add(new JLabel("Forma Prevista Pagamento:"), gbc);

        cmbPagamento = new JComboBox<>(new String[]{"Dinheiro", "Pix", "Cartao", "Cheque"});
        cmbPagamento.setFont(fonte2);
        cmbPagamento.addActionListener(e -> atualizarTotaisOrcamento());
        gbc.gridx = 1; gbc.gridy = 1;
        pnlInferior.add(cmbPagamento, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        pnlInferior.add(new JLabel("Desconto Extra (R$):"), gbc);

        txtDesconto = new JTextField("0.00", 8);
        txtDesconto.setFont(fonte2);
        txtDesconto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { atualizarTotaisOrcamento(); }
        });
        gbc.gridx = 2; gbc.gridy = 1;
        pnlInferior.add(txtDesconto, gbc);

        JButton btnRemover = new JButton("Remover Item");
        btnRemover.setFont(fonte2);
        btnRemover.addActionListener(e -> removerItemCarrinho());
        gbc.gridx = 3; gbc.gridy = 0;
        pnlInferior.add(btnRemover, gbc);

        JButton btnLancar = new JButton("Lançar Pré-Venda");
        btnLancar.setFont(fonte1);
        btnLancar.setBackground(new Color(30, 130, 76));
        btnLancar.setForeground(Color.WHITE);
        btnLancar.addActionListener(e -> lancarOrcamento());
        gbc.gridx = 3; gbc.gridy = 1;
        pnlInferior.add(btnLancar, gbc);

        pnl.add(new JScrollPane(tabelaItens), BorderLayout.CENTER);
        pnl.add(pnlInferior, BorderLayout.SOUTH);

        return pnl;
    }

    private void carregarTabelaProdutos(String busca) {
        modelProdutos.setRowCount(0);
        List<Produto> lista = busca.isEmpty() ? produtoDAO.listar() : produtoDAO.buscarPorNome(busca);
        for (Produto p : lista) {
            modelProdutos.addRow(new Object[]{
                p.getId(), p.getCodigo(), p.getNome(),
                String.format("%.2f", p.getPrecoVenda()), p.getQtdEstoque()
            });
        }
    }

    private void adicionarItemCarrinho() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela primeiro.");
            return;
        }

        int qtd;
        try {
            qtd = Integer.parseInt(txtQtd.getText().trim());
            if (qtd <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.");
            return;
        }

        Produto prod = produtoDAO.buscarPorCodigo(codigo);
        if (prod == null) return;

        if (prod.getQtdEstoque() < qtd) {
            JOptionPane.showMessageDialog(this, "Estoque insuficiente. Disponível: " + prod.getQtdEstoque());
            return;
        }

        for (ItemVenda iv : itensOrcamento) {
            if (iv.getIdProduto() == prod.getId()) {
                if (prod.getQtdEstoque() < (iv.getQtd() + qtd)) {
                    JOptionPane.showMessageDialog(this, "A soma com o carrinho excede o estoque disponível.");
                    return;
                }
                iv.setQtd(iv.getQtd() + qtd);
                iv.setSubtotal(iv.getQtd() * iv.getPrecoUnitario());
                carregarCarrinhoNaTabela();
                return;
            }
        }

        ItemVenda item = new ItemVenda();
        item.setIdProduto(prod.getId());
        item.setPrecoUnitario(prod.getPrecoVenda());
        item.setQtd(qtd);
        item.setSubtotal(qtd * prod.getPrecoVenda());
        item.setNomeProduto(prod.getNome());
        item.setCodigoProduto(prod.getCodigo());

        itensOrcamento.add(item);
        carregarCarrinhoNaTabela();
        JOptionPane.showMessageDialog(this, "Item adicionado ao carrinho!");
    }

    private void carregarCarrinhoNaTabela() {
        modelItens.setRowCount(0);
        totalOrcamento = 0.0;
        for (ItemVenda iv : itensOrcamento) {
            modelItens.addRow(new Object[]{
                iv.getIdProduto(), iv.getCodigoProduto(), iv.getNomeProduto(),
                iv.getQtd(), String.format("%.2f", iv.getPrecoUnitario()), String.format("%.2f", iv.getSubtotal())
            });
            totalOrcamento += iv.getSubtotal();
        }
        atualizarTotaisOrcamento();
    }

    private void removerItemCarrinho() {
        int linha = tabelaItens.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item no carrinho para remover.");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(
            this,
            "Tem certeza que deseja remover este item do carrinho?",
            "Confirmação",
            JOptionPane.YES_NO_OPTION
        );
        if (confirmar != JOptionPane.YES_OPTION) return;

        itensOrcamento.remove(linha);
        carregarCarrinhoNaTabela();
    }

    private void atualizarTotaisOrcamento() {
        String forma = cmbPagamento.getSelectedItem().toString();
        double descontoPag = 0;
        if ("pix".equalsIgnoreCase(forma) || "dinheiro".equalsIgnoreCase(forma)) {
            descontoPag = Math.round(totalOrcamento * 0.10 * 100.0) / 100.0;
        }

        double descontoExtra = 0;
        try {
            descontoExtra = Double.parseDouble(txtDesconto.getText().replace(",", ".").trim());
        } catch (NumberFormatException ignored) {}

        double descontoTotal = descontoPag + descontoExtra;
        double valorFinal    = Math.max(0, totalOrcamento - descontoTotal);

        lblTotal.setText(String.format("Total Bruto: R$ %.2f", totalOrcamento));
        lblValorFinal.setText(String.format("VALOR FINAL: R$ %.2f (Desc: R$ %.2f)", valorFinal, descontoTotal));
    }

    private void lancarOrcamento() {
        if (itensOrcamento.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O carrinho está vazio.");
            return;
        }

        String forma = cmbPagamento.getSelectedItem().toString();
        double descontoPag = 0;
        if ("pix".equalsIgnoreCase(forma) || "dinheiro".equalsIgnoreCase(forma)) {
            descontoPag = Math.round(totalOrcamento * 0.10 * 100.0) / 100.0;
        }

        double descontoExtra = 0;
        try { descontoExtra = Double.parseDouble(txtDesconto.getText().replace(",", ".").trim()); }
        catch (NumberFormatException ignored) {}

        double descontoTotal = descontoPag + descontoExtra;
        double valorFinal    = Math.max(0, totalOrcamento - descontoTotal);

        Venda venda = new Venda();
        venda.setIdVendedor(idVendedor);
        venda.setFormaPagamento(forma.toLowerCase());
        venda.setValorTotal(totalOrcamento);
        venda.setDesconto(descontoTotal);
        venda.setValorFinal(valorFinal);

        int idVenda = vendaDAO.registrar(venda, itensOrcamento);
        if (idVenda == -1) {
            JOptionPane.showMessageDialog(this, "Erro ao lançar orçamento. Tente novamente.",
                "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
            String.format("Orçamento #%d lançado com sucesso!\nValor final: R$ %.2f\nAguardando finalização no caixa.", idVenda, valorFinal),
            "Orçamento Lançado", JOptionPane.INFORMATION_MESSAGE);

        limparOrcamento();
        cmbPagamento.setSelectedIndex(0);
        txtDesconto.setText("0.00");
        carregarTabelaProdutos("");
        abas.setSelectedIndex(0);
    }

    private void limparOrcamento() {
        itensOrcamento.clear();
        modelItens.setRowCount(0);
        txtCodigo.setText("");
        txtQtd.setText("1");
        lblPrecoItem.setText("R$ 0,00");
        totalOrcamento = 0.0;
        atualizarTotaisOrcamento();
    }
}