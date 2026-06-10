package br.com.projeto.view;

import javax.swing.*;
import java.awt.Font;

import br.com.projeto.model.Usuario;

public class InformacoesUsuarioFrame extends JFrame {

    public InformacoesUsuarioFrame(Usuario usuario) {

        setTitle("Informações do Usuário");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblNome = new JLabel(
                usuario.getNomeCompleto() + " - " + usuario.getLogin());
        lblNome.setFont(new Font("Arial", Font.BOLD, 22));
        lblNome.setBounds(20, 20, 500, 30);

        JLabel lblCpf = new JLabel("CPF: " + usuario.getCpf());
        lblCpf.setBounds(20, 60, 400, 20);

        JLabel lblEmail = new JLabel("Email: " + usuario.getEmail());
        lblEmail.setBounds(20, 85, 400, 20);

        JLabel lblCargo = new JLabel("Cargo: " + usuario.getCargo());
        lblCargo.setBounds(20, 110, 400, 20);

        JLabel linha = new JLabel(
                "________________________________________");
        linha.setBounds(20, 140, 400, 20);

        JLabel lblPerfil = new JLabel(
                "Perfil: " + usuario.getPerfil().name());
        lblPerfil.setBounds(20, 170, 400, 20);

        add(lblNome);
        add(lblCpf);
        add(lblEmail);
        add(lblCargo);
        add(linha);
        add(lblPerfil);

        setVisible(true);
    }
}