package br.com.projeto.view;

import javax.swing.*;
import java.awt.Font;
import br.com.projeto.model.Usuario;
import br.com.projeto.repository.ExcelDatabase;



public class ColaboradorFrame extends JFrame {

    private Usuario usuario;

    public ColaboradorFrame(Usuario usuario) {

        this.usuario = usuario;

        setTitle("Área do Colaborador");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // MENU SUPERIOR

        JButton btnInformacoes = new JButton("Informações");
        btnInformacoes.setBounds(10, 10, 120, 30);
        btnInformacoes.addActionListener(e -> {

            new InformacoesUsuarioFrame(usuario);

        });
        
        JButton btnTrocarSenha = new JButton("Trocar Senha");
        btnTrocarSenha.setBounds(140, 10, 120, 30);
        btnTrocarSenha.addActionListener(e -> {

            JPanel painel = new JPanel();
            painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

            JPasswordField txtSenhaAtual = new JPasswordField(15);
            JPasswordField txtNovaSenha = new JPasswordField(15);
            JPasswordField txtConfirmarSenha = new JPasswordField(15);

            painel.add(new JLabel("Senha atual:"));
            painel.add(txtSenhaAtual);

            painel.add(Box.createVerticalStrut(10));

            painel.add(new JLabel("Nova senha:"));
            painel.add(txtNovaSenha);

            painel.add(Box.createVerticalStrut(10));

            painel.add(new JLabel("Confirmar nova senha:"));
            painel.add(txtConfirmarSenha);

            int resultado = JOptionPane.showConfirmDialog(
                    this,
                    painel,
                    "Trocar Senha",
                    JOptionPane.OK_CANCEL_OPTION);

            if (resultado != JOptionPane.OK_OPTION) {
                return;
            }

            String senhaAtual = new String(txtSenhaAtual.getPassword());
            String novaSenha = new String(txtNovaSenha.getPassword());
            String confirmarSenha = new String(txtConfirmarSenha.getPassword());

            if (!usuario.getSenha().equals(senhaAtual)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Senha atual incorreta.");

                return;
            }

            if (novaSenha.length() < 8) {

                JOptionPane.showMessageDialog(
                        this,
                        "A nova senha deve ter no mínimo 8 caracteres.");

                return;
            }

            if (!novaSenha.equals(confirmarSenha)) {

                JOptionPane.showMessageDialog(
                        this,
                        "As senhas não coincidem.");

                return;
            }

            try {

                ExcelDatabase db = new ExcelDatabase();

                db.alterarSenha(usuario.getId(), novaSenha);

                usuario.setSenha(novaSenha);

                db.fechar();

                JOptionPane.showMessageDialog(
                        this,
                        "Senha alterada com sucesso!");

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        "Erro ao alterar senha.");

            }

        });
        

        JButton btnAjuda = new JButton("Ajuda");
        btnAjuda.setBounds(270, 10, 120, 30);
        btnAjuda.addActionListener(e -> {

            JOptionPane.showMessageDialog(
                    this,
                    "Caso tenha alguma dúvida, contate o Admin:\n\n"
                    + "Administrador\n"
                    + "admin@email.com",
                    "Ajuda",
                    JOptionPane.INFORMATION_MESSAGE);

        });

        JButton btnSair = new JButton("Sair");
        btnSair.setBounds(760, 10, 100, 30);
        btnSair.addActionListener(e -> {

            new CadastroUsuarioFrame();

            dispose();

        });

        // IDENTIFICAÇÃO DE USUÁRIO

        JLabel lblNome = new JLabel(usuario.getNomeCompleto());
        lblNome.setFont(new Font("Arial", Font.BOLD, 28));
        lblNome.setBounds(30, 70, 400, 40);

        JLabel lblEmail = new JLabel(usuario.getEmail());
        lblEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        lblEmail.setBounds(35, 110, 300, 20);

        // ÁREA DOS PROJETOS

        JPanel painelProjetos = new JPanel();
        painelProjetos.setLayout(null);
        painelProjetos.setBorder(BorderFactory.createTitledBorder("Projetos"));
        painelProjetos.setBounds(30, 160, 820, 350);

        add(btnInformacoes);
        add(btnTrocarSenha);
        add(btnAjuda);
        add(btnSair);

        add(lblNome);
        add(lblEmail);

        add(painelProjetos);

        setVisible(true);
    }
}