package view;

import dao.EncomendaDAO;
import dao.ProdutoDAO;
import dao.UsuarioDAO;
import dao.VendaDAO;
import model.Encomenda;
import model.Produto;
import model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaGerente extends JFrame {
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 13);
    private final Font fonte2 = new Font("Arial", Font.BOLD, 18);
    private final VendaDAO     vendaDAO     = new VendaDAO();
    private final UsuarioDAO   usuarioDAO   = new UsuarioDAO();
    private final ProdutoDAO   produtoDAO   = new ProdutoDAO();
    private final EncomendaDAO encomendaDAO = new EncomendaDAO();
    private final String nomeGerente;
    private final int    idGerente;
    private JTable tabelaRelatorio, tabelaUsuarios, tabelaEncomendas;
    private DefaultTableModel modelRelatorio, modelUsuarios, modelEncomendas;
    private JLabel lblFaturamento;
    private JTextField txtNomeUser;
    private JPasswordField pswSenhaUsuario;
    private JComboBox<String> cmbPerfilUser;
    private JComboBox<Produto> cmbProdutoEnc;
    private JTextField txtQtdEnc, txtObsEnc;
    private Integer idUsuarioSelecionado = null;
    private Integer idEncomendaSelecionada = null;

    public TelaGerente(String nomeGerente, int idGerente) {
        this.nomeGerente = nomeGerente;
        this.idGerente   = idGerente;

        setTitle("Tela Gerente");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(criarHeader(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Relatório de Vendas", criarAbaRelatorio());
        abas.addTab("Usuários",            criarAbaUsuarios());
        abas.addTab("Pedido de Compra",    criarAbaEncomendas());
        add(abas, BorderLayout.CENTER);

        carregarRelatorio();
        carregarUsuarios();
        carregarEncomendas();
        setVisible(true);
    }

    private JPanel criarHeader() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnl.setBackground(new Color(40, 65, 150));
        pnl.setPreferredSize(new Dimension(Integer.MAX_VALUE, 55));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 10));

        JLabel lblNome = new JLabel("Auto-Peças do Tião");
        lblNome.setFont(new Font("Arial", Font.BOLD, 18));
        lblNome.setForeground(Color.WHITE);
        pnl.add(lblNome);

        JPanel PnlAux = new JPanel();
        PnlAux.setPreferredSize(new Dimension(500, 30));
        PnlAux.setOpaque(false);
        pnl.add(PnlAux);

        JLabel lblFuncionario = new JLabel("Bem vindo Sr. "+nomeGerente + " | GERENTE");
        lblFuncionario.setForeground(Color.WHITE);
        lblFuncionario.setFont(fonte1);
        pnl.add(lblFuncionario);

        JButton btnSair = new JButton("Sair");
        btnSair.setBackground(Color.RED);
        btnSair.setForeground(Color.WHITE);
        btnSair.setFocusPainted(false);
        btnSair.addActionListener(e -> { dispose(); SwingUtilities.invokeLater(TelaLogin::new); });
        pnl.add(btnSair);
        return pnl;
    }

    private JPanel criarAbaRelatorio() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlTotais = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        pnlTotais.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblFaturamento = new JLabel("Faturamento Total: R$ 0,00");
        lblFaturamento.setFont(fonte2);
        lblFaturamento.setForeground(new Color(22, 138, 41));
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> carregarRelatorio());
        pnlTotais.add(lblFaturamento);
        pnlTotais.add(btnAtualizar);

        String[] colunas = {"Vendedor", "Nº Vendas", "Faturamento (R$)", "Comissão (R$)"};
        modelRelatorio = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaRelatorio = new JTable(modelRelatorio);
        tabelaRelatorio.setFont(fonte1);
        tabelaRelatorio.setRowHeight(26);
        tabelaRelatorio.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scroll = new JScrollPane(tabelaRelatorio);
        scroll.setBorder(BorderFactory.createTitledBorder("Desempenho por Vendedor"));

        pnl.add(pnlTotais, BorderLayout.NORTH);
        pnl.add(scroll,    BorderLayout.CENTER);
        return pnl;
    }

    private JPanel criarAbaUsuarios() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Cadastrar Novo Usuário"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.insets  = new Insets(6, 5, 6, 5);
        gbc.weightx = 1;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtNomeUser = new JTextField();
        txtNomeUser.setPreferredSize(new Dimension(0, 32));
        form.add(txtNomeUser, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Senha:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        pswSenhaUsuario = new JPasswordField();
        pswSenhaUsuario.setPreferredSize(new Dimension(0, 32));
        form.add(pswSenhaUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Perfil:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        cmbPerfilUser = new JComboBox<>(new String[]{"vendedor", "caixa", "estoquista"});
        form.add(cmbPerfilUser, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 1; gbc.ipady = 6;
        JButton btnSalvar = new JButton("Cadastrar Usuário");
        btnSalvar.setBackground(new Color(22, 138, 41));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);
        btnSalvar.addActionListener(e -> cadastrarUsuario());
        form.add(btnSalvar, gbc);

        String[] colunas = {"ID", "Nome", "Perfil"};
        modelUsuarios = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaUsuarios = new JTable(modelUsuarios);
        tabelaUsuarios.setFont(fonte1);
        tabelaUsuarios.setRowHeight(26);
        tabelaUsuarios.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabelaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabelaUsuarios.getSelectedRow();
            if (linha >= 0) {
                idUsuarioSelecionado = Integer.parseInt(modelUsuarios.getValueAt(linha, 0).toString());
                txtNomeUser.setText(modelUsuarios.getValueAt(linha, 1).toString());
                cmbPerfilUser.setSelectedItem(modelUsuarios.getValueAt(linha, 2).toString());
                pswSenhaUsuario.setText("");
            }
        });
        JScrollPane scroll = new JScrollPane(tabelaUsuarios);
        scroll.setBorder(BorderFactory.createTitledBorder("Usuários Cadastrados"));

        JButton btnExcluir = new JButton("Remover Usuário");
        btnExcluir.setBackground(new Color(192, 57, 43));
        btnExcluir.setForeground(Color.WHITE);
        btnExcluir.setFocusPainted(false);
        btnExcluir.addActionListener(e -> excluirUsuarioSelecionado());

        JPanel pnlSul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlSul.add(btnExcluir);

        pnl.add(form,   BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);
        pnl.add(pnlSul,  BorderLayout.SOUTH);
        return pnl;
    }

    private JPanel criarAbaEncomendas() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Novo Pedido de Compra"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.weightx = 1;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Produto:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.gridwidth = 3;
        cmbProdutoEnc = new JComboBox<>();
        carregarComboProdutos();
        form.add(cmbProdutoEnc, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Quantidade:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        txtQtdEnc = new JTextField("1");
        txtQtdEnc.setPreferredSize(new Dimension(0, 32));
        form.add(txtQtdEnc, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        form.add(new JLabel("Observação:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.7;
        txtObsEnc = new JTextField();
        txtObsEnc.setPreferredSize(new Dimension(0, 32));
        form.add(txtObsEnc, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; gbc.ipady = 6;
        JButton btnPedido = new JButton("Registrar Pedido de Compra");
        btnPedido.setBackground(new Color(22, 138, 41));
        btnPedido.setForeground(Color.WHITE);
        btnPedido.setFocusPainted(false);
        btnPedido.addActionListener(e -> registrarEncomenda());
        form.add(btnPedido, gbc);

        JPanel formNovoProduto = new JPanel(new GridBagLayout());
        formNovoProduto.setBorder(BorderFactory.createTitledBorder("Solicitar Novo Produto"));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.insets = new Insets(6, 5, 6, 5);
        gbc2.weightx = 1;

        JTextField txtNomeNovo = new JTextField();
        JTextField txtMontadoraNova = new JTextField();
        JTextField txtQtdNova = new JTextField("1");
        JTextField txtObsNova = new JTextField();

        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.weightx = 0;
        formNovoProduto.add(new JLabel("Nome do Produto:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1;
        formNovoProduto.add(txtNomeNovo, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0;
        formNovoProduto.add(new JLabel("Montadora:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1;
        formNovoProduto.add(txtMontadoraNova, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.weightx = 0;
        formNovoProduto.add(new JLabel("Quantidade:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1;
        formNovoProduto.add(txtQtdNova, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 3; gbc2.weightx = 0;
        formNovoProduto.add(new JLabel("Observação:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1;
        formNovoProduto.add(txtObsNova, gbc2);

        JButton btnNovoPedido = new JButton("Registrar Solicitação de Novo Produto");
        btnNovoPedido.setBackground(new Color(22, 138, 41));
        btnNovoPedido.setForeground(Color.WHITE);
        btnNovoPedido.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "Solicitação: " + txtNomeNovo.getText() + " / " + txtMontadoraNova.getText() +
                "\nQtd: " + txtQtdNova.getText() + "\nObs: " + txtObsNova.getText(),
                "Pedido gerado visualmente",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        gbc2.gridx = 0; gbc2.gridy = 4; gbc2.gridwidth = 2;
        formNovoProduto.add(btnNovoPedido, gbc2);

        String[] colunas = {"ID", "Produto", "Qtd", "Observação", "Status", "Data Solicitação"};
        modelEncomendas = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaEncomendas = new JTable(modelEncomendas);
        tabelaEncomendas.setFont(fonte1);
        tabelaEncomendas.setRowHeight(26);
        tabelaEncomendas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scroll = new JScrollPane(tabelaEncomendas);
        scroll.setBorder(BorderFactory.createTitledBorder("Histórico de Pedidos"));

        JPanel topoPedidos = new JPanel();
        topoPedidos.setLayout(new BoxLayout(topoPedidos, BoxLayout.Y_AXIS));
        topoPedidos.add(form);
        topoPedidos.add(Box.createVerticalStrut(12));
        topoPedidos.add(formNovoProduto);

        JButton btnConfirmar = new JButton("Confirmar Recebimento (Aprovar)");
        btnConfirmar.setBackground(new Color(22, 138, 41));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.addActionListener(e -> confirmarEncomenda());

        JButton btnRemoverEnc = new JButton("Remover Pedido");
        btnRemoverEnc.setBackground(new Color(192, 57, 43));
        btnRemoverEnc.setForeground(Color.WHITE);
        btnRemoverEnc.addActionListener(e -> removerEncomenda());

        JPanel pnlAcoesEnc = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlAcoesEnc.add(btnConfirmar);
        pnlAcoesEnc.add(btnRemoverEnc);

        tabelaEncomendas.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabelaEncomendas.getSelectedRow();
            if (linha >= 0) {
                idEncomendaSelecionada = Integer.parseInt(modelEncomendas.getValueAt(linha, 0).toString());
            }
        });

        pnl.add(topoPedidos, BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);
        pnl.add(pnlAcoesEnc, BorderLayout.SOUTH);
        return pnl;
    }

    private JPanel criarAbaFaturamento(){
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Faturamento - Auto Peças Tiao"));
        form.setPreferredSize(new Dimension(Integer.MAX_VALUE, 100));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.weightx = 1;

        JPanel pnlTotais = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        pnlTotais.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblFaturamento = new JLabel("Faturamento Total: R$ 0,00");
        lblFaturamento.setFont(fonte2);
        lblFaturamento.setForeground(new Color(22, 138, 41));

        
        pnl.add(form, BorderLayout.NORTH);
        pnl.add(pnlTotais, BorderLayout.CENTER);
        return pnl;
    }

    private void carregarRelatorio() {
        modelRelatorio.setRowCount(0);
        List<Object[]> dados = vendaDAO.relatorioVendedores();
        for (Object[] linha : dados) {
            modelRelatorio.addRow(new Object[]{
                linha[0],
                linha[1],
                String.format("%.2f", linha[2]),
                String.format("%.2f", linha[3])
            });
        }
        double faturamento = vendaDAO.faturamentoTotal();
        lblFaturamento.setText(String.format("Faturamento Total: R$ %.2f", faturamento));
    }

    private void carregarUsuarios() {
        modelUsuarios.setRowCount(0);
        for (Usuario u : usuarioDAO.listar()) {
            modelUsuarios.addRow(new Object[]{u.getId(), u.getNome(), u.getPerfil()});
        }
    }

    private void cadastrarUsuario() {
        String nome  = txtNomeUser.getText().trim();
        String senha = new String(pswSenhaUsuario.getPassword()).trim();
        if (nome.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha Nome e Senha.");
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setSenha(senha);
        usuario.setPerfil(cmbPerfilUser.getSelectedItem().toString());
        usuarioDAO.salvar(usuario);
        JOptionPane.showMessageDialog(this, "Usuário \"" + nome + "\" cadastrado!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        txtNomeUser.setText("");
        pswSenhaUsuario.setText("");
        carregarUsuarios();
    }

    private void carregarComboProdutos() {
        cmbProdutoEnc.removeAllItems();
        for (Produto p : produtoDAO.listar()) cmbProdutoEnc.addItem(p);
    }

    private void carregarEncomendas() {
            modelEncomendas.setRowCount(0);
            for (Encomenda e : encomendaDAO.listar()) {
                modelEncomendas.addRow(new Object[]{
                    e.getId(), e.getNomeProduto(), e.getQtd(),
                    e.getObservacao(), e.getStatus(),
                    e.getDataSolicitacao()
                });
            }
            idEncomendaSelecionada = null;
        }

    private void confirmarEncomenda() {
        if (idEncomendaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela para confirmar.");
            return;
        }

        Encomenda enc = encomendaDAO.buscarPorId(idEncomendaSelecionada);

        if (enc == null) {
            JOptionPane.showMessageDialog(this, "Pedido não encontrado.");
            return;
        }
        if(enc.getStatus().equalsIgnoreCase("recebida")){
            JOptionPane.showMessageDialog(this, "Pedido ja entregue!");
            return;
        }

        produtoDAO.adicionarEstoque(enc.getIdProduto(), enc.getQtd());

        encomendaDAO.atualizarStatus(idEncomendaSelecionada, "recebida");

        JOptionPane.showMessageDialog(this, "Pedido confirmado e estoque atualizado!");

        carregarEncomendas();
    }

    private void removerEncomenda() {
        if (idEncomendaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela para remover.");
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this, "Deseja excluir este pedido de compra?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            encomendaDAO.excluir(idEncomendaSelecionada);
            JOptionPane.showMessageDialog(this, "Pedido removido.");
            carregarEncomendas();
        }
    }

    private void excluirUsuarioSelecionado() {
        if (idUsuarioSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela.");
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(
            this,
            "Tem certeza que deseja remover este usuário?",
            "Confirmar exclusão",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmar != JOptionPane.YES_OPTION) return;

        usuarioDAO.excluir(idUsuarioSelecionado);
        JOptionPane.showMessageDialog(this, "Usuário removido com sucesso.");
        carregarUsuarios();
        txtNomeUser.setText("");
        pswSenhaUsuario.setText("");
        idUsuarioSelecionado = null;
    }

    private void registrarEncomenda() {
        Produto produto = (Produto) cmbProdutoEnc.getSelectedItem();
        if (produto == null) { JOptionPane.showMessageDialog(this, "Selecione um produto."); return; }
        int qtd;
        try { qtd = Integer.parseInt(txtQtdEnc.getText().trim()); if (qtd <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Quantidade inválida."); return; }

        Encomenda enc = new Encomenda();
        enc.setIdProduto(produto.getId());
        enc.setIdSolicitante(idGerente);
        enc.setQtd(qtd);
        enc.setObservacao(txtObsEnc.getText().trim());
        encomendaDAO.salvar(enc);
        JOptionPane.showMessageDialog(this, "Pedido de compra registrado!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        txtQtdEnc.setText("1");
        txtObsEnc.setText("");
        carregarEncomendas();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaGerente("GERENTE", 1));
    }
}