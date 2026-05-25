package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

import dao.ProdutoDAO;
import model.Produto;


public class TelaAutoatendimento extends JFrame {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private JTextField txtBusca;
    private JTable tabela;
    private DefaultTableModel tabelaModel;
    private final String[] MONTADORAS = {"TODAS", "VW", "GM", "FIAT", "PEUGEOT"};
    private String filtroMontadora = "TODAS";
    private JLabel lblQtdResultados;
    public TelaAutoatendimento() {
        configurarJanela();
        construirInterface();
        carregarTabela("", "TODAS");
        setVisible(true);
    }

    private void configurarJanela() {
        setTitle("Auto Peças do Tião — Autoatendimento");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void construirInterface() {
        JPanel fundo = new JPanel(new BorderLayout());
        fundo.setBorder(new EmptyBorder(10, 10, 10, 10));

        fundo.add(criarHeader(),    BorderLayout.NORTH);
        fundo.add(criarCentro(),    BorderLayout.CENTER);
        fundo.add(criarRodape(),    BorderLayout.SOUTH);

        setContentPane(fundo);
    }

    private JPanel criarHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(0, 0, 0, 0));
        header.setBackground(new Color(40, 65, 150));

        JPanel pnlAux = new JPanel();
        pnlAux.setLayout(new BoxLayout(pnlAux, BoxLayout.X_AXIS));
        pnlAux.setBorder(new EmptyBorder(0, 0, 0, 0));
        pnlAux.setBackground(new Color(40, 65, 150));

        JPanel pnlMsgs = new JPanel();
        pnlMsgs.setLayout(new BoxLayout(pnlMsgs, BoxLayout.Y_AXIS));
        pnlMsgs.setBackground(new Color(40, 65, 150));

        JPanel pnlLogo = new JPanel();
        pnlLogo.setMaximumSize(new Dimension(160, 160));
        pnlLogo.setBackground(new Color(40, 65, 150));
        String caminhoImagem = "res/LogoG.jpeg"; 
        ImageIcon imagemRedimensionada = ajustarImagem(caminhoImagem, 200, 120);
        JLabel labelImagem = new JLabel(imagemRedimensionada);
        pnlLogo.add(labelImagem);
        pnlMsgs.add(pnlLogo);

        JLabel lblTitulo = new JLabel("CONSULTA DE PEÇAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Busque pelo nome da peça ou código SKU");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setForeground(Color.WHITE);

        pnlMsgs.add(lblTitulo);
        pnlMsgs.add(Box.createVerticalStrut(5));
        pnlMsgs.add(lblSub);
        pnlMsgs.add(Box.createVerticalStrut(10));
        pnlAux.add(pnlLogo);
        pnlAux.add(pnlMsgs);

        JPanel pnlBusca = new JPanel(new BorderLayout(5, 0));
        txtBusca = new JTextField();

        txtBusca.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                carregarTabela(txtBusca.getText(), filtroMontadora);
            }
        });

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> carregarTabela(txtBusca.getText(), filtroMontadora));

        pnlBusca.add(new JLabel("Código/Nome: "), BorderLayout.WEST);
        pnlBusca.add(txtBusca,  BorderLayout.CENTER);
        pnlBusca.add(btnBuscar, BorderLayout.EAST);

        header.add(pnlAux);
        header.add(pnlBusca);
        return header;
    }

    private JPanel criarCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 5));
        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlFiltros.add(new JLabel("Montadora:"));
        JComboBox<String> cmbMontadoras = new JComboBox<>(MONTADORAS);
        cmbMontadoras.addActionListener(e -> {
            filtroMontadora = cmbMontadoras.getSelectedItem().toString();
            carregarTabela(txtBusca.getText(), filtroMontadora);
        });
        pnlFiltros.add(cmbMontadoras);

        String[] cols = {"SKU", "Produto", "Montadora", "Preço (R$)", "Status"};
        tabelaModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(tabelaModel);
        tabela.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(tabela);

        centro.add(pnlFiltros, BorderLayout.NORTH);
        centro.add(scroll,     BorderLayout.CENTER);
        return centro;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(new EmptyBorder(5, 0, 0, 0));

        lblQtdResultados = new JLabel("0 produto(s) encontrado(s)");
        JLabel lblAjuda = new JLabel("Precisa de ajuda? Chame um atendente.");

        rodape.add(lblQtdResultados, BorderLayout.WEST);
        rodape.add(lblAjuda,         BorderLayout.EAST);
        return rodape;
    }

    private void carregarTabela(String busca, String montadora) {
        tabelaModel.setRowCount(0);
        String buscaLower = busca.trim().toLowerCase();
        int count = 0;

        List<Produto> lista;
        if (buscaLower.isEmpty()) {
            lista = produtoDAO.listar();
        } else {
            lista = produtoDAO.buscarPorNome(buscaLower);
        }

        for (Produto p : lista) {
            String sku = p.getCodigo(); 
            String nome = p.getNome();
            String marca = p.getNome(); 
            boolean passaMarca = montadora.equals("TODAS")
                || marca.toUpperCase().contains(montadora.toUpperCase());

            if (passaMarca) {
                String status = (p.getQtdEstoque() > 0) ? "Disponível" : "Indisponível";

                tabelaModel.addRow(new Object[]{
                    sku, 
                    nome, 
                    montadora.equals("TODAS") ? "Geral" : montadora, 
                    String.format("%.2f", p.getPrecoVenda()),
                    status
                });
                count++;
            }
        }
        
        lblQtdResultados.setText(count + " produto(s) encontrado(s)");
    }

    private ImageIcon ajustarImagem(String caminho, int largura, int altura) {
        ImageIcon iconOriginal = new ImageIcon(caminho);
        Image imgOriginal = iconOriginal.getImage();
        Image imgNova = imgOriginal.getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
        
        return new ImageIcon(imgNova);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(TelaAutoatendimento::new);
    }
}
