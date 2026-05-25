package view;

import dao.ProdutoDAO;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaEstoquista extends JFrame {
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 13);
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final String nomeEstoquista;
    private JTextField txtCodigo, txtNome, txtCusto, txtQtd, txtBusca;
    private JLabel lblPrecoCalculado;
    private JTable tabelaEstoque;
    private DefaultTableModel modelEstoque;

    public TelaEstoquista(String nomeEstoquista) {
        this.nomeEstoquista = nomeEstoquista;

        setTitle("Módulo de Estoque - Usuário: " + nomeEstoquista);
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(criarHeader(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("Arial", Font.PLAIN, 14));
        abas.addTab("Cadastrar / Entrada de Mercadoria", criarAbaCadastro());
        abas.addTab("Estoque Atual",                    criarAbaEstoque());
        add(abas, BorderLayout.CENTER);

        carregarEstoque("");
        setVisible(true);
    }

    private JPanel criarHeader() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnl.setBackground(new Color(40, 65, 150));
        JLabel lblUser = new JLabel("Estoquista: " + nomeEstoquista);
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Arial", Font.PLAIN, 14));
        pnl.add(lblUser);
        return pnl;
    }

    private JPanel criarAbaCadastro() {
        JPanel pnl = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnl.add(new JLabel("Código de Referência:"), gbc);
        txtCodigo = new JTextField(20);
        txtCodigo.setFont(fonte1);
        gbc.gridx = 1;
        pnl.add(txtCodigo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnl.add(new JLabel("Nome do Produto / Peça:"), gbc);
        txtNome = new JTextField(20);
        txtNome.setFont(fonte1);
        gbc.gridx = 1;
        pnl.add(txtNome, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnl.add(new JLabel("Preço de Custo / Compra (R$):"), gbc);
        txtCusto = new JTextField("0.00", 20);
        txtCusto.setFont(fonte1);
        txtCusto.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calcularPrecoEstimadoVenda();
            }
        });
        txtCusto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                calcularPrecoEstimadoVenda();
            }
        });
        gbc.gridx = 1;
        pnl.add(txtCusto, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        pnl.add(new JLabel("Quantidade Inicial em Estoque:"), gbc);
        txtQtd = new JTextField("0", 20);
        txtQtd.setFont(fonte1);
        gbc.gridx = 1;
        pnl.add(txtQtd, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        pnl.add(new JLabel("Preço Sugerido de Venda (+40%):"), gbc);
        lblPrecoCalculado = new JLabel("R$ 0,00");
        lblPrecoCalculado.setFont(new Font("Arial", Font.BOLD, 16));
        lblPrecoCalculado.setForeground(new Color(40, 65, 150));
        gbc.gridx = 1;
        pnl.add(lblPrecoCalculado, gbc);

        JButton btnSalvar = new JButton("Salvar Produto");
        btnSalvar.setFont(new Font("Arial", Font.BOLD, 14));
        btnSalvar.setBackground(new Color(40, 65, 150));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.addActionListener(e -> salvarProduto());
        gbc.gridx = 1; gbc.gridy = 5;
        pnl.add(btnSalvar, gbc);

        return pnl;
    }

    private JPanel criarAbaEstoque() {
        JPanel pnl = new JPanel(new BorderLayout());

        JPanel pnlTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        txtBusca = new JTextField(20);
        txtBusca.setFont(fonte1);
        JButton btnBuscar = new JButton("Filtrar");
        btnBuscar.addActionListener(e -> carregarEstoque(txtBusca.getText().trim()));
        JButton btnLimpar = new JButton("Ver Tudo");
        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            carregarEstoque("");
        });

        JButton btnExcluir = new JButton("Excluir Produto");
        btnExcluir.setBackground(new Color(192, 57, 43));
        btnExcluir.setForeground(Color.WHITE);
        btnExcluir.addActionListener(e -> excluirProdutoSelecionado());

        pnlTopo.add(new JLabel("Buscar por Peça ou Código:"));
        pnlTopo.add(txtBusca);
        pnlTopo.add(btnBuscar);
        pnlTopo.add(btnLimpar);
        pnlTopo.add(Box.createHorizontalStrut(30));
        pnlTopo.add(btnExcluir);

        String[] colunas = {"ID", "Código", "Nome", "Preço Custo (R$)", "Preço Venda (R$)", "Qtd Estoque"};
        modelEstoque = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int l, int c) { return false; }
        };

        tabelaEstoque = new JTable(modelEstoque);
        tabelaEstoque.setFont(fonte1);
        tabelaEstoque.setRowHeight(24);

        pnl.add(pnlTopo, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tabelaEstoque), BorderLayout.CENTER);

        return pnl;
    }

    private void calcularPrecoEstimadoVenda() {
        try {
            double custo = Double.parseDouble(txtCusto.getText().replace(",", ".").trim());
            double venda = custo * 1.40;
            lblPrecoCalculado.setText(String.format("R$ %.2f", venda));
        } catch (NumberFormatException e) {
            lblPrecoCalculado.setText("R$ 0,00");
        }
    }

    private void salvarProduto() {
        if (txtCodigo.getText().trim().isEmpty() || txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, preencha o código e o nome do produto.");
            return;
        }

        try {
            Produto p = new Produto();
            p.setCodigo(txtCodigo.getText().trim().toUpperCase());
            p.setNome(txtNome.getText().trim());
            p.setPrecoCompra(Double.parseDouble(txtCusto.getText().replace(",", ".").trim()));
            p.setQtdEstoque(Integer.parseInt(txtQtd.getText().trim()));

            produtoDAO.salvar(p);
            JOptionPane.showMessageDialog(this,
                "Produto \"" + p.getNome() + "\" salvo!\nPreço de venda automático: " + String.format("R$ %.2f", p.getPrecoCompra() * 1.40),
                "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
            carregarEstoque("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifique os valores numéricos digitados (Custo e Quantidade).");
        }
    }

    private void excluirProdutoSelecionado() {
        int linha = tabelaEstoque.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela para poder excluí-lo.");
            return;
        }

        int id = (int) modelEstoque.getValueAt(linha, 0);
        String nome = modelEstoque.getValueAt(linha, 2).toString();

        int confirmar = JOptionPane.showConfirmDialog(
            this,
            "Tem certeza absoluta que deseja excluir o produto \"" + nome + "\" do sistema?",
            "Confirmação de Exclusão",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmar != JOptionPane.YES_OPTION) return;

        produtoDAO.excluir(id);
        JOptionPane.showMessageDialog(this, "Produto removido com sucesso.");
        carregarEstoque("");
    }

    private void limparCampos() {
        txtCodigo.setText("");
        txtNome.setText("");
        txtCusto.setText("0.00");
        txtQtd.setText("0");
        lblPrecoCalculado.setText("R$ 0,00");
    }

    private void carregarEstoque(String busca) {
        modelEstoque.setRowCount(0);
        List<Produto> lista = busca.isEmpty() ? produtoDAO.listar() : produtoDAO.buscarPorNome(busca);
        for (Produto p : lista) {
            modelEstoque.addRow(new Object[]{
                p.getId(), p.getCodigo(), p.getNome(),
                String.format("%.2f", p.getPrecoCompra()),
                String.format("%.2f", p.getPrecoVenda()),
                p.getQtdEstoque()
            });
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaEstoquista("estoquista teste"));
    }
}