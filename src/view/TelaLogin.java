package view;

import dao.UsuarioDAO;
import model.Usuario;

import javax.swing.*;
import java.awt.*;
/*cadastro de produtos
montadoras, volkswagen, fiat, chevrolet, peugeot
peças gerais, autoatendimento, caixa, busca por nome ou codigo
cargo,  1 caixa autoatendimento, 3 vendedor, 1 faxineira, 1 auxiliar serviço geral, 1 adm, 1 estoquista
vendedor ganha 1% de venda, pagamento dinheiro, cartão, cheque, pix
40% do valor de compra da peça, 10% de desconto caso seja dinheiro/pix, 
sistema de encomenda*/

public class TelaLogin extends JFrame{
    private final Font fonte1 = new Font("Arial", Font.PLAIN, 20);
    private JTextField txtNome;
    private JPasswordField pswSenha;
    private UsuarioDAO usuarioDAO;
    public TelaLogin(){
        this.usuarioDAO = new UsuarioDAO();
        setTitle("Auto peças - Login");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        Container c = getContentPane();
        setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        add(Box.createVerticalStrut(40));
        JLabel lblSaudacao = new JLabel("Bem-Vindo", SwingConstants.CENTER);
        lblSaudacao.setFont(new Font("SansSerif", Font.PLAIN, 26));
        lblSaudacao.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(lblSaudacao);

        JPanel pnlComponentes = new JPanel();
        pnlComponentes.setLayout(new BoxLayout(pnlComponentes, BoxLayout.Y_AXIS));
        pnlComponentes.setBackground(new Color(240, 240, 240));
        pnlComponentes.setMaximumSize(new Dimension(400,500));
        pnlComponentes.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlComponentes.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 3),
            BorderFactory.createEmptyBorder(50,50,50,50)
        ));
        add(pnlComponentes);

        JLabel lblNome = new JLabel("Nome");
        lblNome.setFont(fonte1);
        lblNome.setAlignmentX(LEFT_ALIGNMENT);
        pnlComponentes.add(lblNome);

        pnlComponentes.add(Box.createVerticalStrut(20));
        txtNome = new JTextField();
        txtNome.setAlignmentX(LEFT_ALIGNMENT);
        txtNome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pnlComponentes.add(txtNome);

        pnlComponentes.add(Box.createVerticalStrut(40));
        JLabel lblSenha = new JLabel("Senha");
        lblSenha.setFont(fonte1);
        lblSenha.setAlignmentX(LEFT_ALIGNMENT);
        pnlComponentes.add(lblSenha);

        pnlComponentes.add(Box.createVerticalStrut(20));
        pswSenha = new JPasswordField();
        pswSenha.setAlignmentX(LEFT_ALIGNMENT);
        pswSenha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pnlComponentes.add(pswSenha);

        pnlComponentes.add(Box.createVerticalStrut(80));
        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.setFont(new Font("Arial", Font.BOLD, 32));
        btnEntrar.setPreferredSize(new Dimension(200, 60));
        btnEntrar.setBackground(new Color(22, 138, 41));
        btnEntrar.setFocusPainted(false);
        btnEntrar.addActionListener(e -> realizarLogin());

        JPanel pnlAuxBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlAuxBtn.setAlignmentX(LEFT_ALIGNMENT);
        pnlAuxBtn.setOpaque(false);
        pnlAuxBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        pnlAuxBtn.add(btnEntrar);

        pnlComponentes.add(pnlAuxBtn);

        setVisible(true);
    }
    public void realizarLogin(){
        String nome = txtNome.getText().trim();
        String senha = new String(pswSenha.getPassword()).trim();

        if(nome.isEmpty() || senha.isEmpty()){
            JOptionPane.showMessageDialog(this, "Preencha o campo de nome e senha");
        }
        Usuario usuario = usuarioDAO.autenticar(nome, senha);

        if (usuario != null) {
            String perfil = usuario.getPerfil();
            String nomeParaEnviar = txtNome.getText().trim().toUpperCase();
            int idParaEnviar = usuario.getId();
            if ("gerente".equals(perfil)) {  
                dispose();
                SwingUtilities.invokeLater(() -> new TelaGerente(nomeParaEnviar, idParaEnviar));
            } else if ("estoquista".equals(perfil)) {
                dispose();
                SwingUtilities.invokeLater(() -> new TelaEstoquista(nomeParaEnviar));
            } else if ("caixa".equals(perfil)) {
                dispose();
                SwingUtilities.invokeLater(() -> new TelaPDV(nomeParaEnviar, idParaEnviar));
            } else if ("vendedor".equals(perfil)) {
                dispose();
                SwingUtilities.invokeLater(() -> new TelaVendedor(nomeParaEnviar, idParaEnviar));
            } else if ("autoatendimento".equals(perfil)) {
                dispose();
                SwingUtilities.invokeLater(() -> new TelaAutoatendimento(nomeParaEnviar, idParaEnviar));
            } else {
                pswSenha.setText("");
                pswSenha.requestFocus();
            }
        } else {
            pswSenha.setText("");
            pswSenha.requestFocus();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TelaLogin::new);
    }
}
