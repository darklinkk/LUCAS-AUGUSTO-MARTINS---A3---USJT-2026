package br.com.projeto.app;

import br.com.projeto.model.*;
import br.com.projeto.repository.ExcelDatabase;
import br.com.projeto.view.CadastroUsuarioFrame;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {

        new CadastroUsuarioFrame();

        try {
            ExcelDatabase db = new ExcelDatabase();

            Usuario u1 = new Usuario(0, "Lucas Silva", "12345678900", "lucas@email.com",
                    "Gerente de Projetos", "lucas", "123", Perfil.COLABORADOR);

            int idUsuario = db.inserirUsuario(u1);

            Projeto p1 = new Projeto(0, "Sistema de Controle", "Controle de projetos",
                    LocalDate.of(2026, 1, 10),
                    LocalDate.of(2026, 3, 10),
                    StatusProjeto.PLANEJADO,
                    idUsuario);

            int idProjeto = db.inserirProjeto(p1);

            Equipe e1 = new Equipe(0, "Equipe Alpha", "Equipe responsável pelo desenvolvimento");
            int idEquipe = db.inserirEquipe(e1);

            db.vincularUsuarioNaEquipe(idEquipe, idUsuario);
            db.vincularProjetoNaEquipe(idEquipe, idProjeto);

            System.out.println("Usuários cadastrados: " + db.listarUsuarios().size());
            System.out.println("Projetos cadastrados: " + db.listarProjetos().size());
            System.out.println("Equipes cadastradas: " + db.listarEquipes().size());

            db.fechar();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}