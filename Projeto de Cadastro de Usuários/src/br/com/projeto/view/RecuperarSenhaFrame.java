package br.com.projeto.view;

import javax.swing.*;

import br.com.projeto.model.Usuario;
import br.com.projeto.repository.ExcelDatabase;

public class RecuperarSenhaFrame extends JFrame {

    private JTextField txtEmail;
    private JTextField txtCpf;

    public RecuperarSenhaFrame() {

        setTitle("Recuperação de Senha");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(50, 40, 80, 25);

        txtEmail = new JTextField();
        txtEmail.setBounds(130, 40, 200, 25);

        JLabel lblCpf = new JLabel("CPF:");
        lblCpf.setBounds(50, 80, 80, 25);

        txtCpf = new JTextField();
        txtCpf.setBounds(130, 80, 200, 25);

        JButton btnVerificar = new JButton("Verificar");
        btnVerificar.setBounds(130, 130, 120, 30);
        btnVerificar.addActionListener(e -> {

            try {

                ExcelDatabase db = new ExcelDatabase();

                String email = txtEmail.getText().trim();
                String cpf = txtCpf.getText().trim();

                Usuario usuario = db.buscarUsuarioPorEmailECpf(email, cpf);

                if (usuario == null) {

                    JOptionPane.showMessageDialog(
                        null,
                        "E-mail ou CPF inválidos."
                    );

                    return;
                }

                JOptionPane.showMessageDialog(
                    null,
                    "Sua senha é: " + usuario.getSenha()
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    null,
                    "Erro: " + ex.getMessage()
                );
            }

        });

        add(lblEmail);
        add(txtEmail);

        add(lblCpf);
        add(txtCpf);

        add(btnVerificar);

        setVisible(true);
    }
}