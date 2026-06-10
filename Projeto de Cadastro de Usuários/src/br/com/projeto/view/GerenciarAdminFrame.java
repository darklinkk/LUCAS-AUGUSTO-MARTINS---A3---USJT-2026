package br.com.projeto.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import br.com.projeto.model.Usuario;
import br.com.projeto.repository.ExcelDatabase;

import java.awt.event.ActionEvent;
import java.util.List;

public class GerenciarAdminFrame extends JFrame {

    private JTable tabela;
    private DefaultTableModel modelo;

    public GerenciarAdminFrame() {

        setTitle("Gerenciar Administradores");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(null);

        modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Nome");
        modelo.addColumn("Login");
        modelo.addColumn("Email");

        tabela = new JTable(modelo);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBounds(20, 20, 640, 250);

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.setBounds(180, 300, 120, 30);
        btnAdicionar.addActionListener(e -> {

            new AdminCadastroFrame();

        });
        JButton btnRemover = new JButton("Remover");
        btnRemover.setBounds(360, 300, 120, 30);
        btnRemover.addActionListener((ActionEvent e) -> {

            String idTexto = JOptionPane.showInputDialog(
                    this,
                    "Digite o ID do administrador que deseja remover:"
            );

            if (idTexto == null) {
                return; // usuário clicou em Cancelar
            }

            try {

                int id = Integer.parseInt(idTexto);

                ExcelDatabase db = new ExcelDatabase();

                boolean removido = db.removerAdministrador(id);

                db.fechar();

                if (removido) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Administrador removido com sucesso!"
                    );

                    carregarAdministradores();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Administrador não encontrado."
                    );
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Digite um ID válido."
                );

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        this,
                        "Erro ao remover administrador."
                );
            }
        });

        add(scroll);
        add(btnAdicionar);
        add(btnRemover);

        carregarAdministradores();

        setVisible(true);
    }

    private void carregarAdministradores() {

        try {

            modelo.setRowCount(0);

            ExcelDatabase db = new ExcelDatabase();

            List<Usuario> admins = db.listarAdministradores();

            for (Usuario usuario : admins) {

                modelo.addRow(new Object[] {
                        usuario.getId(),
                        usuario.getNomeCompleto(),
                        usuario.getLogin(),
                        usuario.getEmail()
                });
            }

            db.fechar();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}