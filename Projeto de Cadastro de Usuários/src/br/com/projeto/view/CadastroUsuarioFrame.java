package br.com.projeto.view;

import javax.swing.*;
import br.com.projeto.repository.ExcelDatabase;
import br.com.projeto.model.Usuario;
import br.com.projeto.model.Perfil;


public class CadastroUsuarioFrame extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtSenha;

    public CadastroUsuarioFrame() {

//CAIXAS PREENCHÍVEIS 
    	
        setTitle("Login");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel lblUsuario = new JLabel("Usuário:");
        lblUsuario.setBounds(50, 50, 80, 25);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(130, 50, 180, 25);

        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setBounds(50, 90, 80, 25);

        txtSenha = new JPasswordField();
        txtSenha.setBounds(130, 90, 180, 25);
        
        
//BOTÃO DE ENTRAR
        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.setBounds(130, 140, 100, 30);

        btnEntrar.addActionListener(e -> {

            try {

                String login = txtUsuario.getText();
                String senha = new String(txtSenha.getPassword());

                ExcelDatabase db = new ExcelDatabase();

                Usuario usuarioEncontrado = db.validarLogin(login, senha);

                if (usuarioEncontrado != null) {

                    if (usuarioEncontrado.getPerfil() == Perfil.COLABORADOR) {

                    	new ColaboradorFrame(usuarioEncontrado);
                        dispose();

                    } else if (usuarioEncontrado.getPerfil() == Perfil.ADMINISTRADOR) {

                    	new AdministradorFrame(usuarioEncontrado);

                        dispose();

                    }

                } else {

                    JOptionPane.showMessageDialog(null,
                            "Usuário ou senha inválidos!");

                }

                db.fechar();

            } catch (Exception ex) {
                ex.printStackTrace();
            }

        });
        
        
// BOTÃO NOVO USUÁRIO
        JButton btnNovoUsuario = new JButton("Novo Usuário");
        btnNovoUsuario.setBounds(50, 200, 120, 25);
        btnNovoUsuario.addActionListener(e -> {
            new CadastroNovoUsuarioFrame();
        });
        
        
// BOTÃO ESQUECI MINHA SENHA
        JButton btnEsqueciSenha = new JButton("Esqueci minha senha");
        btnEsqueciSenha.setBounds(180, 200, 160, 25);
        btnEsqueciSenha.addActionListener(e -> {
            new RecuperarSenhaFrame();
        });;

        add(lblUsuario);
        add(txtUsuario);
        add(lblSenha);
        add(txtSenha);
        add(btnEntrar);
        add(btnNovoUsuario);
        add(btnEsqueciSenha);

        setVisible(true);
    }
}