package view;

import dao.ProdutoDAO;
import dao.VendaDAO;
import model.ItemVenda;
import model.Produto;
import model.Venda;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class TelaAutoatendimento extends JFrame {
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 16);
    private final Font fonte2 = new Font("Arial", Font.PLAIN, 13);
    private final Font fonte3 = new Font("Arial", Font.BOLD, 18);

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final VendaDAO vendaDAO = new VendaDAO();
    private final List<ItemVenda> itensOrcamento = new ArrayList<>();

    private JTextField txtBusca;
    private JComboBox<String> cmbMontadoras;
    private JTable tabelaProdutos;
    private DefaultTableModel modelProdutos;
    private JLabel lblQtdResultados;

    private JTable tabelaItens;
    private DefaultTableModel modelItens;
    private JTextField txtCodigo, txtQtd;
    private JLabel lblPrecoItem, lblTotal, lblValorFinal;
    private JComboBox<String> cmbPagamento;
    private JTabbedPane abas;

    private double totalOrcamento = 0.0;
    private final String nomeAutoatendimento;
    private final int idAutoatendimento;

    public TelaAutoatendimento() {
        this("Autoatendimento", 0);
    }

    public TelaAutoatendimento(String nomeAutoatendimento, int idAutoatendimento) {
        this.nomeAutoatendimento = nomeAutoatendimento;
        this.idAutoatendimento = idAutoatendimento;
        configurarJanela();
        construirInterface();
        carregarTabelaProdutos();
        setVisible(true);
    }

    private void configurarJanela() {
        setTitle("Auto Peças do Tião — Autoatendimento");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void construirInterface() {
        JPanel fundo = new JPanel(new BorderLayout());
        fundo.setBorder(new EmptyBorder(10, 10, 10, 10));
        fundo.add(criarHeader(), BorderLayout.NORTH);

        abas = new JTabbedPane();
        abas.setFont(fonte1);
        abas.addTab("Consulta", criarAbaConsulta());
        abas.addTab("Pré-venda", criarAbaPreVenda());
        fundo.add(abas, BorderLayout.CENTER);

        setContentPane(fundo);
    }

    private JPanel criarHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 15, 10, 15));
        header.setBackground(new Color(40, 65, 150));

        JPanel pnlTitulo = new JPanel();
        pnlTitulo.setOpaque(false);
        pnlTitulo.setLayout(new BoxLayout(pnlTitulo, BoxLayout.Y_AXIS));
        pnlTitulo.setBorder(BorderFactory.createEmptyBorder(30,0,0,0));

        JLabel lblTitulo = new JLabel("AUTOATENDIMENTO");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Consulte peças, selecione itens e envie a pré-venda para o caixa.");
        lblSub.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSub.setForeground(Color.WHITE);

        pnlTitulo.add(lblTitulo);
        pnlTitulo.add(Box.createVerticalStrut(4));
        pnlTitulo.add(lblSub);

        JLabel lblOperador = new JLabel(nomeAutoatendimento + " | Autoatendimento");
        lblOperador.setFont(new Font("Arial", Font.PLAIN, 14));
        lblOperador.setForeground(Color.WHITE);

        header.add(pnlTitulo, BorderLayout.WEST);

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/res/LogoG.jpeg"));
            Image img = icon.getImage().getScaledInstance(260, 150, Image.SCALE_SMOOTH);
            JLabel lblLogo = new JLabel(new ImageIcon(img));
            header.add(lblLogo, BorderLayout.CENTER);
        } catch (Exception e) {
            System.out.println("Erro ao carregar imagem: " + e.getMessage());
        }

        header.add(lblOperador, BorderLayout.EAST);
        return header;
    }

    private JPanel criarAbaConsulta() {
        JPanel painel = new JPanel(new BorderLayout(0, 8));

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlFiltros.setBorder(BorderFactory.createTitledBorder("Consulta de produtos"));

        txtBusca = new JTextField();
        txtBusca.setPreferredSize(new Dimension(240, 30));
        txtBusca.setFont(fonte2);
        txtBusca.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { carregarTabelaProdutos(); }
        });

        cmbMontadoras = new JComboBox<>();
        cmbMontadoras.setFont(fonte2);
        cmbMontadoras.addItem("TODAS");
        cmbMontadoras.addActionListener(e -> carregarTabelaProdutos());

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setFont(fonte2);
        btnBuscar.addActionListener(e -> carregarTabelaProdutos());

        JButton btnTodos = new JButton("Ver todos");
        btnTodos.setFont(fonte2);
        btnTodos.addActionListener(e -> {
            txtBusca.setText("");
            cmbMontadoras.setSelectedItem("TODAS");
            carregarTabelaProdutos();
        });

        pnlFiltros.add(new JLabel("Busca por nome/código:"));
        pnlFiltros.add(txtBusca);
        pnlFiltros.add(new JLabel("Montadora:"));
        pnlFiltros.add(cmbMontadoras);
        pnlFiltros.add(btnBuscar);
        pnlFiltros.add(btnTodos);

        String[] colunas = {"ID", "Código", "Produto", "Montadora", "Preço (R$)", "Estoque", "Status"};
        modelProdutos = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabelaProdutos = new JTable(modelProdutos);
        tabelaProdutos.setFont(fonte2);
        tabelaProdutos.setRowHeight(26);
        tabelaProdutos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabelaProdutos.removeColumn(tabelaProdutos.getColumnModel().getColumn(0));
        tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherItemSelecionado();
        });
        tabelaProdutos.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabelaProdutos.getSelectedRow() >= 0) {
                    abas.setSelectedIndex(1);
                    txtQtd.requestFocus();
                    txtQtd.selectAll();
                }
            }
        });

        lblQtdResultados = new JLabel("0 produto(s) encontrado(s)");
        JLabel lblAjuda = new JLabel("Clique em uma linha para preencher código e preço; dê duplo clique para ir à pré-venda.");

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(lblQtdResultados, BorderLayout.WEST);
        rodape.add(lblAjuda, BorderLayout.EAST);

        painel.add(pnlFiltros, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarAbaPreVenda() {
        JPanel painel = new JPanel(new BorderLayout(0, 8));

        painel.add(criarPainelAdicionar(), BorderLayout.NORTH);

        String[] colunas = {"ID Produto", "Código", "Nome", "Qtd", "Preço Un. (R$)", "Subtotal (R$)"};
        modelItens = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaItens = new JTable(modelItens);
        tabelaItens.setFont(fonte2);
        tabelaItens.setRowHeight(26);
        tabelaItens.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        painel.add(new JScrollPane(tabelaItens), BorderLayout.CENTER);
        painel.add(criarPainelFechamento(), BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarPainelAdicionar() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        pnl.setBorder(BorderFactory.createTitledBorder("Adicionar item selecionado"));

        txtCodigo = new JTextField(12);
        txtCodigo.setFont(fonte1);
        txtCodigo.setEditable(false);

        txtQtd = new JTextField("1", 5);
        txtQtd.setFont(fonte1);

        lblPrecoItem = new JLabel("R$ 0,00");
        lblPrecoItem.setFont(fonte3);
        lblPrecoItem.setForeground(new Color(30, 130, 76));

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.setFont(fonte1);
        btnAdicionar.setBackground(new Color(30, 130, 76));
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.addActionListener(e -> adicionarItemCarrinho());

        pnl.add(new JLabel("Código:"));
        pnl.add(txtCodigo);
        pnl.add(new JLabel("Quantidade:"));
        pnl.add(txtQtd);
        pnl.add(new JLabel("Preço:"));
        pnl.add(lblPrecoItem);
        pnl.add(btnAdicionar);
        return pnl;
    }

    private JPanel criarPainelFechamento() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTotal = new JLabel("Subtotal: R$ 0,00");
        lblTotal.setFont(fonte1);
        gbc.gridx = 0; gbc.gridy = 0;
        pnl.add(lblTotal, gbc);

        lblValorFinal = new JLabel("TOTAL: R$ 0,00");
        lblValorFinal.setFont(fonte3);
        lblValorFinal.setForeground(new Color(150, 40, 40));
        gbc.gridx = 0; gbc.gridy = 1;
        pnl.add(lblValorFinal, gbc);

        cmbPagamento = new JComboBox<>(new String[]{"Dinheiro", "Pix", "Cartao", "Cheque"});
        cmbPagamento.setFont(fonte2);
        cmbPagamento.addActionListener(e -> atualizarTotaisOrcamento());
        gbc.gridx = 1; gbc.gridy = 0;
        pnl.add(new JLabel("Pagamento previsto:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        pnl.add(cmbPagamento, gbc);

        JButton btnRemover = new JButton("Remover item");
        btnRemover.setFont(fonte2);
        btnRemover.addActionListener(e -> removerItemCarrinho());
        gbc.gridx = 2; gbc.gridy = 0;
        pnl.add(btnRemover, gbc);

        JButton btnLancar = new JButton("Lançar pré-venda");
        btnLancar.setFont(fonte1);
        btnLancar.setBackground(new Color(40, 65, 150));
        btnLancar.setForeground(Color.WHITE);
        btnLancar.addActionListener(e -> lancarPreVenda());
        gbc.gridx = 2; gbc.gridy = 1;
        pnl.add(btnLancar, gbc);

        return pnl;
    }

    private void carregarTabelaProdutos() {
        if (modelProdutos == null) return;
        String busca = txtBusca == null ? "" : txtBusca.getText().trim();
        String montadora = cmbMontadoras == null || cmbMontadoras.getSelectedItem() == null
            ? "TODAS" : cmbMontadoras.getSelectedItem().toString();

        modelProdutos.setRowCount(0);
        List<Produto> lista = busca.isEmpty() ? produtoDAO.listar() : produtoDAO.buscarPorNome(busca);
        atualizarComboMontadoras(lista);

        int count = 0;
        for (Produto p : lista) {
            String montadoraProduto = tratarMontadora(p.getMontadora());
            boolean passaMontadora = "TODAS".equalsIgnoreCase(montadora)
                || montadoraProduto.equalsIgnoreCase(montadora);
            if (!passaMontadora) continue;

            modelProdutos.addRow(new Object[]{
                p.getId(),
                p.getCodigo(),
                p.getNome(),
                montadoraProduto,
                String.format("%.2f", p.getPrecoVenda()),
                p.getQtdEstoque(),
                p.getQtdEstoque() > 0 ? "Disponível" : "Indisponível"
            });
            count++;
        }
        lblQtdResultados.setText(count + " produto(s) encontrado(s)");
    }

    private void atualizarComboMontadoras(List<Produto> produtos) {
        if (cmbMontadoras == null) return;
        String selecionada = cmbMontadoras.getSelectedItem() == null ? "TODAS" : cmbMontadoras.getSelectedItem().toString();
        java.util.Set<String> montadoras = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Produto p : produtos) {
            String montadora = tratarMontadora(p.getMontadora());
            if (!montadora.equals("GERAL")) montadoras.add(montadora);
        }
        cmbMontadoras.removeActionListener(cmbMontadoras.getActionListeners()[0]);
        cmbMontadoras.removeAllItems();
        cmbMontadoras.addItem("TODAS");
        for (String m : montadoras) cmbMontadoras.addItem(m);
        cmbMontadoras.setSelectedItem(montadoras.contains(selecionada) ? selecionada : "TODAS");
        cmbMontadoras.addActionListener(e -> carregarTabelaProdutos());
    }

    private String tratarMontadora(String montadora) {
        if (montadora == null || montadora.trim().isEmpty()) return "GERAL";
        return montadora.trim();
    }

    private void preencherItemSelecionado() {
        int linhaView = tabelaProdutos.getSelectedRow();
        if (linhaView < 0) return;
        int linha = tabelaProdutos.convertRowIndexToModel(linhaView);
        txtCodigo.setText(modelProdutos.getValueAt(linha, 1).toString());
        lblPrecoItem.setText("R$ " + modelProdutos.getValueAt(linha, 4).toString());
    }

    private void adicionarItemCarrinho() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na aba de consulta primeiro.");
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
        if (prod == null) {
            JOptionPane.showMessageDialog(this, "Produto não encontrado.");
            return;
        }

        if (prod.getQtdEstoque() < qtd) {
            JOptionPane.showMessageDialog(this, "Estoque insuficiente. Disponível: " + prod.getQtdEstoque());
            return;
        }

        for (ItemVenda iv : itensOrcamento) {
            if (iv.getIdProduto() == prod.getId()) {
                if (prod.getQtdEstoque() < (iv.getQtd() + qtd)) {
                    JOptionPane.showMessageDialog(this, "A soma com a lista excede o estoque disponível.");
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
        item.setCodigoProduto(prod.getCodigo());
        item.setNomeProduto(prod.getNome());
        item.setPrecoUnitario(prod.getPrecoVenda());
        item.setQtd(qtd);
        item.setSubtotal(qtd * prod.getPrecoVenda());
        itensOrcamento.add(item);
        carregarCarrinhoNaTabela();
        JOptionPane.showMessageDialog(this, "Item adicionado à pré-venda.");
    }

    private void carregarCarrinhoNaTabela() {
        modelItens.setRowCount(0);
        totalOrcamento = 0.0;
        for (ItemVenda iv : itensOrcamento) {
            modelItens.addRow(new Object[]{
                iv.getIdProduto(), iv.getCodigoProduto(), iv.getNomeProduto(), iv.getQtd(),
                String.format("%.2f", iv.getPrecoUnitario()), String.format("%.2f", iv.getSubtotal())
            });
            totalOrcamento += iv.getSubtotal();
        }
        atualizarTotaisOrcamento();
    }

    private void removerItemCarrinho() {
        int linha = tabelaItens.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item para remover.");
            return;
        }
        itensOrcamento.remove(linha);
        carregarCarrinhoNaTabela();
    }

    private void atualizarTotaisOrcamento() {
        if (cmbPagamento == null) return;
        String forma = cmbPagamento.getSelectedItem().toString();
        double desconto = calcularDescontoPagamento(totalOrcamento, forma);
        double valorFinal = Math.max(0, totalOrcamento - desconto);
        lblTotal.setText(String.format("Subtotal: R$ %.2f", totalOrcamento));
        lblValorFinal.setText(String.format("TOTAL: R$ %.2f (Desc: R$ %.2f)", valorFinal, desconto));
    }

    private double calcularDescontoPagamento(double valor, String forma) {
        if ("pix".equalsIgnoreCase(forma) || "dinheiro".equalsIgnoreCase(forma)) {
            return Math.round(valor * 0.10 * 100.0) / 100.0;
        }
        return 0.0;
    }

    private void lancarPreVenda() {
        if (itensOrcamento.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A lista de itens está vazia.");
            return;
        }

        String forma = cmbPagamento.getSelectedItem().toString();
        double desconto = calcularDescontoPagamento(totalOrcamento, forma);
        double valorFinal = Math.max(0, totalOrcamento - desconto);

        Venda venda = new Venda();
        venda.setIdVendedor(idAutoatendimento);
        venda.setFormaPagamento(forma.toLowerCase());
        venda.setValorTotal(totalOrcamento);
        venda.setDesconto(desconto);
        venda.setValorFinal(valorFinal);

        int idVenda = vendaDAO.registrar(venda, itensOrcamento);
        if (idVenda == -1) {
            JOptionPane.showMessageDialog(this,
                "Erro ao lançar pré-venda. Verifique se existe um usuário de autoatendimento válido e tente novamente.",
                "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
            String.format("Pré-venda #%d lançada com sucesso!\nValor final: R$ %.2f\nDirija-se ao caixa para pagamento.", idVenda, valorFinal),
            "Pré-venda lançada", JOptionPane.INFORMATION_MESSAGE);

        limparPreVenda();
        carregarTabelaProdutos();
        abas.setSelectedIndex(0);
    }

    private void limparPreVenda() {
        itensOrcamento.clear();
        modelItens.setRowCount(0);
        txtCodigo.setText("");
        txtQtd.setText("1");
        lblPrecoItem.setText("R$ 0,00");
        cmbPagamento.setSelectedIndex(0);
        totalOrcamento = 0.0;
        atualizarTotaisOrcamento();
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(TelaAutoatendimento::new);
    }
}
