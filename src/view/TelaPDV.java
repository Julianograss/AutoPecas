package view;

import dao.VendaDAO;
import model.Venda;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaPDV extends JFrame {
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 16);
    private final Font fonte2 = new Font("Arial", Font.PLAIN, 13);
    private final Font fonte3 = new Font("Arial", Font.BOLD, 18);
    private JTable tabelaVendas;
    private DefaultTableModel modelVendas;
    private JLabel lblSubtotal, lblDesconto, lblTotal;
    private JComboBox<String> cmbPagamento;
    private int idVendaSelecionada = -1;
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
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnl.setBackground(new Color(41, 128, 185));
        JLabel lblUser = new JLabel("Operador Caixa: " + nomeCaixa + " (ID: " + idCaixa + ")");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(fonte1);
        pnl.add(lblUser);
        return pnl;
    }

    private JPanel criarPnlListagem() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBorder(BorderFactory.createTitledBorder("Pré-Vendas Pendentes (Aguardando Pagamento)"));

        String[] colunas = {"ID Venda", "Vendedor", "Valor Total (R$)", "Data Lançamento"};
        modelVendas = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int l, int c) { return false; }
        };

        tabelaVendas = new JTable(modelVendas);
        tabelaVendas.setFont(fonte1);
        tabelaVendas.setRowHeight(28);
        tabelaVendas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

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
        cmbPagamento.addActionListener(e -> calcularValoresTela());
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

    private void carregarPreVendas() {
        modelVendas.setRowCount(0);
        idVendaSelecionada = -1;
        lblSubtotal.setText("Subtotal: R$ 0,00");
        lblDesconto.setText("Desconto (10%): R$ 0,00");
        lblTotal.setText("TOTAL: R$ 0,00");

        List<Venda> preVendas = vendaDAO.listarPreVendas();
        for (Venda v : preVendas) {
            modelVendas.addRow(new Object[]{
                v.getId(), v.getNomeVendedor(), v.getValorTotal(), v.getDataVenda()
            });
        }
    }

    private void calcularValoresTela() {
        if (idVendaSelecionada < 0) return;

        int linha = tabelaVendas.getSelectedRow();
        double valorTotal = (double) modelVendas.getValueAt(linha, 2);

        String forma = cmbPagamento.getSelectedItem().toString();
        double desconto = 0;

        if ("pix".equalsIgnoreCase(forma) || "dinheiro".equalsIgnoreCase(forma)) {
            desconto = Math.round(valorTotal * 0.10 * 100.0) / 100.0;
        }

        double total = valorTotal - desconto;

        lblSubtotal.setText(String.format("Subtotal: R$ %.2f", valorTotal));
        lblDesconto.setText(String.format("Desconto (10%%): R$ %.2f", desconto));
        lblTotal.setText(String.format("TOTAL: R$ %.2f", total));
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

        boolean ok = vendaDAO.finalizar(idVendaSelecionada, forma.toLowerCase(), idCaixa);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "Venda finalizada com sucesso!\nComissão do vendedor registrada automaticamente.",
                "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarPreVendas();
        } else {
            JOptionPane.showMessageDialog(this,
                "Erro ao finalizar venda. Verifique o estoque e tente novamente.",
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}