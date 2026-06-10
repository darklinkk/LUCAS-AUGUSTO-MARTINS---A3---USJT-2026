package br.com.projeto.view;

import javax.swing.*;
import br.com.projeto.model.Usuario;
import br.com.projeto.repository.ExcelDatabase;

public class AdministradorFrame extends JFrame {

    private Usuario usuario;

    public AdministradorFrame(Usuario usuario) {

        this.usuario = usuario;

        setTitle("Área do Administrador");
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

        JButton btnGerenciarAdmin = new JButton("Gerenciar Admin");
        btnGerenciarAdmin.setBounds(270, 10, 200, 30);

        btnGerenciarAdmin.addActionListener(e -> {

            new GerenciarAdminFrame();

        });
        

        JButton btnSair = new JButton("Sair");
        btnSair.setBounds(760, 10, 100, 30);
        btnSair.addActionListener(e -> {

            new CadastroUsuarioFrame();

            dispose();

        });

     // Nome do usuário
        JLabel lblNome = new JLabel(usuario.getNomeCompleto());
        lblNome.setBounds(20, 60, 400, 40);
        lblNome.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 28));

        // Email
        JLabel lblEmail = new JLabel(usuario.getEmail());
        lblEmail.setBounds(25, 95, 400, 25);

     // PAINEL USUÁRIOS
        JPanel painelUsuarios = new JPanel();
        painelUsuarios.setBorder(
                BorderFactory.createTitledBorder("Gerenciamento de Usuários")
        );
        painelUsuarios.setBounds(20, 140, 390, 350);
        painelUsuarios.setLayout(null);

        // PAINEL PROJETOS
        JPanel painelProjetos = new JPanel();
        painelProjetos.setBorder(
                BorderFactory.createTitledBorder("Projetos")
        );
        painelProjetos.setBounds(450, 140, 390, 350);
        painelProjetos.setLayout(null);

        add(painelUsuarios);
        add(painelProjetos);
        add(lblNome);
        add(lblEmail);
        add(btnInformacoes);
        add(btnTrocarSenha);
        add(btnGerenciarAdmin);
        add(btnSair);

        setVisible(true);
    }
}