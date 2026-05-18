package view;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class TelaVendedor extends JFrame{
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 16);
    private JTable tabela;
    private DefaultTableModel modelo;
    public TelaVendedor(){
        setTitle("Tela Vendedor");
        setSize(1200, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JTabbedPane abas = new JTabbedPane();
        abas.add("Produtos Estoque", criarAbaProdutos());
        abas.add("Orçamento", criarAbaOrcamento());
        
        add(abas);
        setVisible(true);
    }
    private JPanel criarAbaProdutos(){
        JPanel pnl = new JPanel(new BorderLayout());

        JPanel pnlAux = new JPanel(new BorderLayout());
        pnl.add(pnlAux, BorderLayout.CENTER);

        JPanel pnlBusca = new JPanel();
        pnlBusca.setPreferredSize(new Dimension(Integer.MAX_VALUE, 70));
        pnlBusca.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pnlAux.add(pnlBusca, BorderLayout.NORTH);

        JTextField txtBusca = new JTextField("Busca por Codigo/Nome", SwingConstants.CENTER);
        txtBusca.setForeground(Color.LIGHT_GRAY);
        txtBusca.setPreferredSize(new Dimension(250, 50));
        txtBusca.setFont(new Font("Arial", Font.BOLD, 20));
        pnlBusca.add(txtBusca);

        String[] colunas = {"Codigo", "Nome", "Montadora", "Custo", "Preço venda", "Quantidade estoque"};
        modelo = new DefaultTableModel(colunas, 0);
        tabela = new JTable(modelo);
        JScrollPane scrollPane = new JScrollPane(tabela);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pnlAux.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlOperacoes = new JPanel();
        pnlOperacoes.setLayout(new BoxLayout(pnlOperacoes, BoxLayout.Y_AXIS));
        pnlOperacoes.setBackground(new Color(220,220,220));
        pnlOperacoes.setPreferredSize(new Dimension(250, Integer.MAX_VALUE));
        pnlOperacoes.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        pnl.add(pnlOperacoes, BorderLayout.EAST);  

        JPanel pnlLogo = new JPanel();
        pnlLogo.setMaximumSize(new Dimension(210, 210));
        pnlLogo.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        String caminhoImagem = "res/Logo.jpeg"; 
        ImageIcon imagemRedimensionada = ajustarImagem(caminhoImagem, 200, 200);
        JLabel labelImagem = new JLabel(imagemRedimensionada);
        pnlLogo.add(labelImagem);
        pnlOperacoes.add(pnlLogo);

        JLabel lblQtd = new JLabel("Quantidade");
        lblQtd.setFont(fonte1);


        return pnl;
    }
    private JPanel criarAbaOrcamento(){
        JPanel pnl = new JPanel(new BorderLayout());

        return pnl;
    }
    private ImageIcon ajustarImagem(String caminho, int largura, int altura) {
        ImageIcon iconOriginal = new ImageIcon(caminho);
        Image imgOriginal = iconOriginal.getImage();
        Image imgNova = imgOriginal.getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
        
        return new ImageIcon(imgNova);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaVendedor());
    }
}
