package br.com.projeto.view;

import javax.swing.*;
import br.com.projeto.model.Perfil;
import br.com.projeto.model.Usuario;
import br.com.projeto.repository.ExcelDatabase;

public class AdminCadastroFrame extends JFrame {

    public AdminCadastroFrame() {

        setTitle("Cadastro de Administrador");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(null);

        JLabel lblNome = new JLabel("Nome:");
        lblNome.setBounds(30, 30, 100, 25);

        JTextField txtNome = new JTextField();
        txtNome.setBounds(150, 30, 250, 25);

        JLabel lblCpf = new JLabel("CPF:");
        lblCpf.setBounds(30, 70, 100, 25);

        JTextField txtCpf = new JTextField();
        txtCpf.setBounds(150, 70, 250, 25);

        JLabel lblEmail = new JLabel("E-mail:");
        lblEmail.setBounds(30, 110, 100, 25);

        JTextField txtEmail = new JTextField();
        txtEmail.setBounds(150, 110, 250, 25);

        JLabel lblCargo = new JLabel("Cargo:");
        lblCargo.setBounds(30, 150, 100, 25);

        JTextField txtCargo = new JTextField();
        txtCargo.setBounds(150, 150, 250, 25);
        txtCargo.setText("Administrador");
        txtCargo.setEditable(false);

        JLabel lblLogin = new JLabel("Login:");
        lblLogin.setBounds(30, 190, 100, 25);

        JTextField txtLogin = new JTextField();
        txtLogin.setBounds(150, 190, 250, 25);

        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setBounds(30, 230, 100, 25);

        JPasswordField txtSenha = new JPasswordField();
        txtSenha.setBounds(150, 230, 250, 25);

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.setBounds(180, 300, 120, 35);

        btnCadastrar.addActionListener(e -> {

        	String nome = txtNome.getText().trim();
            String cpf = txtCpf.getText().trim();
            String email = txtEmail.getText().trim();
            String cargo = txtCargo.getText().trim();
            String login = txtLogin.getText().trim();
            String senha = new String(txtSenha.getPassword()).trim();

            if (nome.isEmpty() ||
                cpf.isEmpty() ||
                email.isEmpty() ||
                cargo.isEmpty() ||
                login.isEmpty() ||
                senha.isEmpty()) {

                JOptionPane.showMessageDialog(
                        null,
                        "Todos os campos são obrigatórios."
                );

                return;
            }
         // CPF: apenas números e exatamente 11 dígitos
            if (!cpf.matches("\\d{11}")) {

                JOptionPane.showMessageDialog(
                        null,
                        "CPF deve conter exatamente 11 números."
                );

                return;
            }

            // E-mail deve conter @
            if (!email.contains("@")) {

                JOptionPane.showMessageDialog(
                        null,
                        "E-mail inválido."
                );

                return;
            }

            // Senha mínima de 8 caracteres
            if (senha.length() < 8) {

                JOptionPane.showMessageDialog(
                        null,
                        "A senha deve possuir no mínimo 8 caracteres."
                );

                return;
            }
            try {
            	
                Usuario usuario = new Usuario();

                usuario.setNomeCompleto(txtNome.getText());
                usuario.setCpf(txtCpf.getText());
                usuario.setEmail(txtEmail.getText());
                usuario.setCargo(txtCargo.getText());
                usuario.setLogin(txtLogin.getText());
                usuario.setSenha(new String(txtSenha.getPassword()));

                // Por enquanto vamos definir todo mundo como Colaborador
                usuario.setPerfil(Perfil.ADMINISTRADOR);

                ExcelDatabase db = new ExcelDatabase();
                
                if (db.cpfExiste(cpf)) {

                    JOptionPane.showMessageDialog(
                            null,
                            "CPF já cadastrado."
                    );

                    return;
                }

                if (db.emailExiste(email)) {

                    JOptionPane.showMessageDialog(
                            null,
                            "E-mail já cadastrado."
                    );

                    return;
                }

                if (db.loginExiste(login)) {

                    JOptionPane.showMessageDialog(
                            null,
                            "Login já cadastrado."
                    );

                    return;
                }
                
                db.inserirUsuario(usuario);

                db.fechar();

                JOptionPane.showMessageDialog(
                        null,
                        "Usuário cadastrado com sucesso!"
                );

                dispose();

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        ex.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE
                );

            }

        });

        add(lblNome);
        add(txtNome);

        add(lblCpf);
        add(txtCpf);

        add(lblEmail);
        add(txtEmail);

        add(lblCargo);
        add(txtCargo);

        add(lblLogin);
        add(txtLogin);

        add(lblSenha);
        add(txtSenha);

        add(btnCadastrar);

        setVisible(true);
    }
}