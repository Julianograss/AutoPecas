package view;

import dao.VendaDAO;
import model.Venda;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaPDV extends JFrame {
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 16);
    private final Font fonte2 = new Font("Arial", Font.PLAIN, 14);
    private final Font fonte3 = new Font("Arial", Font.BOLD, 22);
    private JTable tabelaVendas;
    private DefaultTableModel modelVendas;
    private JLabel lblSubtotal, lblDesconto, lblTotal;
    private JComboBox<String> cmbPagamento;
    private int idVendaSelecionada = -1;
    private JTextField txtValorRecebido;
    private JLabel lblTroco;
    private JPanel pnlDinheiro;
    private final VendaDAO vendaDAO = new VendaDAO();
    private final String nomeCaixa;
    private final int    idCaixa;

    public TelaPDV(String nomeCaixa, int idCaixa) {
        this.nomeCaixa = nomeCaixa;
        this.idCaixa   = idCaixa;

        setTitle("PDV - Caixa - Operador: " + nomeCaixa);
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(criarHeader(),    BorderLayout.NORTH);
        add(criarPnlListagem(),  BorderLayout.CENTER);
        add(criarPnlPagamento(), BorderLayout.EAST);

        carregarPreVendas();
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

        JLabel lblFuncionario = new JLabel(nomeCaixa + " | Caixa");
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

    private JPanel criarPnlListagem() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBorder(BorderFactory.createTitledBorder("Pré-Vendas Pendentes (Aguardando Pagamento)"));

        String[] colunas = {"ID Venda", "Vendedor", "Subtotal (R$)", "Desconto (R$)", "Total (R$)", "Data Lançamento"};
        modelVendas = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int l, int c) { return false; }
        };

        tabelaVendas = new JTable(modelVendas);
        tabelaVendas.setFont(fonte1);
        tabelaVendas.setRowHeight(30);
        tabelaVendas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
        tabelaVendas.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabelaVendas.getSelectedRow();
            if (linha >= 0) {
                idVendaSelecionada = (int) modelVendas.getValueAt(linha, 0);
                calcularValoresTela();
            }
        });

        JButton btnAtualizar = new JButton("Atualizar Lista");
        btnAtualizar.setFont(fonte2);
        btnAtualizar.addActionListener(e -> carregarPreVendas());
        
        pnl.add(new JScrollPane(tabelaVendas), BorderLayout.CENTER);
        pnl.add(btnAtualizar, BorderLayout.SOUTH);
        return pnl;
    }

    private JPanel criarPnlPagamento() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setPreferredSize(new Dimension(380, 0));
        pnl.setBorder(BorderFactory.createTitledBorder("Fechamento / Recebimento"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0;
        pnl.add(new JLabel("Forma de Pagamento Real:"), gbc);

        cmbPagamento = new JComboBox<>(new String[]{"Dinheiro", "Pix", "Cartao", "Cheque"});
        cmbPagamento.setFont(fonte1);
        gbc.gridy = 6;
        pnlDinheiro = new JPanel(new GridBagLayout());
        pnlDinheiro.setOpaque(false);
        GridBagConstraints gbcDin = new GridBagConstraints();
        gbcDin.insets = new Insets(6, 0, 6, 0);
        gbcDin.fill = GridBagConstraints.HORIZONTAL;
        gbcDin.gridx = 0;

        JLabel lblRecebido = new JLabel("Valor recebido:");
        lblRecebido.setFont(fonte1);
        gbcDin.gridy = 0;
        pnlDinheiro.add(lblRecebido, gbcDin);

        txtValorRecebido = new JTextField();
        txtValorRecebido.setFont(fonte2);
        txtValorRecebido.setPreferredSize(new Dimension(0, 35));
        gbcDin.gridy = 1;
        pnlDinheiro.add(txtValorRecebido, gbcDin);

        lblTroco = new JLabel("Troco: R$ 0,00");
        lblTroco.setFont(fonte3);
        lblTroco.setForeground(new Color(22, 138, 41));
        gbcDin.gridy = 2;
        pnlDinheiro.add(lblTroco, gbcDin);

        txtValorRecebido.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calcularValoresTela(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calcularValoresTela(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        pnl.add(pnlDinheiro, gbc);

        cmbPagamento.addActionListener(e -> {
            atualizarVisibilidadePagamento();
            calcularValoresTela();
        });
        gbc.gridy = 1;
        pnl.add(cmbPagamento, gbc);

        lblSubtotal = new JLabel("Subtotal: R$ 0,00");
        lblSubtotal.setFont(fonte1);
        gbc.gridy = 2;
        pnl.add(lblSubtotal, gbc);

        lblDesconto = new JLabel("Desconto (10%): R$ 0,00");
        lblDesconto.setFont(fonte1);
        lblDesconto.setForeground(new Color(39, 174, 96));
        gbc.gridy = 3;
        pnl.add(lblDesconto, gbc);

        lblTotal = new JLabel("TOTAL: R$ 0,00");
        lblTotal.setFont(fonte3);
        lblTotal.setForeground(new Color(192, 57, 43));
        gbc.gridy = 4;
        pnl.add(lblTotal, gbc);

        JButton btnFinalizar = new JButton("Confirmar Pagamento e Emitir");
        btnFinalizar.setFont(fonte1);
        btnFinalizar.setBackground(new Color(39, 174, 96));
        btnFinalizar.setForeground(Color.WHITE);
        btnFinalizar.setPreferredSize(new Dimension(0, 50));
        btnFinalizar.addActionListener(e -> finalizarVenda());
        gbc.gridy = 5;
        pnl.add(btnFinalizar, gbc);

        return pnl;
    }

    private void atualizarVisibilidadePagamento() {
        boolean dinheiro = "Dinheiro".equalsIgnoreCase(cmbPagamento.getSelectedItem().toString());
        pnlDinheiro.setVisible(dinheiro);

        if (!dinheiro) {
            txtValorRecebido.setText("");
            lblTroco.setText("Troco: R$ 0,00");
        }

        revalidate();
        repaint();
    }

    private void carregarPreVendas() {
        modelVendas.setRowCount(0);
        idVendaSelecionada = -1;
        lblSubtotal.setText("Subtotal: R$ 0,00");
        lblDesconto.setText("Desconto (10%): R$ 0,00");
        lblTotal.setText("TOTAL: R$ 0,00");

        List<Venda> preVendas = vendaDAO.listarPreVendas();
        for (Venda v : preVendas) {
            modelVendas.addRow(new Object[]{
                v.getId(), v.getNomeVendedor(), v.getValorTotal(), v.getDesconto(), v.getValorFinal(), v.getDataVenda()
            });
        }
    }

    private void calcularValoresTela() {
        if (idVendaSelecionada < 0) return;

        int linha = tabelaVendas.getSelectedRow();
        if (linha < 0) return;

        double valorTotal = Double.parseDouble(modelVendas.getValueAt(linha, 2).toString());
        double desconto = Double.parseDouble(modelVendas.getValueAt(linha, 3).toString());
        double total = Double.parseDouble(modelVendas.getValueAt(linha, 4).toString());
        String forma = cmbPagamento.getSelectedItem().toString();

        lblSubtotal.setText(String.format("Subtotal: R$ %.2f", valorTotal));
        lblDesconto.setText(String.format("Desconto já aplicado: R$ %.2f", desconto));
        lblTotal.setText(String.format("TOTAL: R$ %.2f", total));

        if ("Dinheiro".equalsIgnoreCase(forma)) {
            double recebido = 0;
            try {
                recebido = Double.parseDouble(txtValorRecebido.getText().replace(",", ".").trim());
            } catch (NumberFormatException ignored) {}

            double troco = recebido - total;
            if (troco < 0) troco = 0;

            lblTroco.setText(String.format("Troco: R$ %.2f", troco));
        }
    }

    private void finalizarVenda() {
        if (idVendaSelecionada < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma pré-venda na lista.");
            return;
        }
        String forma = cmbPagamento.getSelectedItem().toString();
        
        int confirmar = JOptionPane.showConfirmDialog(this,
            "Confirmar recebimento de " + lblTotal.getText() + " via " + forma + "?",
            "Confirmar Pagamento", JOptionPane.YES_NO_OPTION);

        if (confirmar != JOptionPane.YES_OPTION) return;

        double valorTotal = Double.parseDouble(lblTotal.getText().replace("TOTAL: R$ ", "").replace(",", ".").trim());

        if ("Dinheiro".equalsIgnoreCase(forma)) {
            double recebido = 0;
            try {
                recebido = Double.parseDouble(txtValorRecebido.getText().replace(",", ".").trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Digite o valor recebido em dinheiro.");
                return;
            }

            if (recebido < valorTotal) {
                JOptionPane.showMessageDialog(this, "O valor recebido é menor que o total.");
                return;
            }
        }

        boolean ok = vendaDAO.finalizar(idVendaSelecionada, forma.toLowerCase(), idCaixa);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "Venda finalizada com sucesso!",
                "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarPreVendas();
        } else {
            JOptionPane.showMessageDialog(this,
                "Erro ao finalizar venda. Verifique o estoque e tente novamente.",
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPDV("caixa", 999));
    }
}