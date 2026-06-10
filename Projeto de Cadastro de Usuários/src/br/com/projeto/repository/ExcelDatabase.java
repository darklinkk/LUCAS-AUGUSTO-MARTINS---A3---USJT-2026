package br.com.projeto.repository;

import br.com.projeto.model.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExcelDatabase {
    private static final String ARQUIVO = "banco_dados.xlsx";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Workbook workbook;

    public ExcelDatabase() throws IOException {
        File file = new File(ARQUIVO);

        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                workbook = WorkbookFactory.create(fis);
            }
        } else {
            workbook = new XSSFWorkbook();
            criarAbasSeNaoExistirem();
            salvar();
        }

        criarAbasSeNaoExistirem();
    }

    private void criarAbasSeNaoExistirem() {
        criarAbaComCabecalho("usuarios", new String[]{
                "id", "nomeCompleto", "cpf", "email", "cargo", "login", "senha", "perfil"
        });

        criarAbaComCabecalho("projetos", new String[]{
                "id", "nome", "descricao", "dataInicio", "dataTerminoPrevista", "status", "gerenteResponsavelId"
        });

        criarAbaComCabecalho("equipes", new String[]{
                "id", "nome", "descricao"
        });

        criarAbaComCabecalho("equipe_membros", new String[]{
                "equipeId", "usuarioId"
        });

        criarAbaComCabecalho("equipe_projetos", new String[]{
                "equipeId", "projetoId"
        });
    }

    private void criarAbaComCabecalho(String nomeAba, String[] cabecalhos) {
        Sheet sheet = workbook.getSheet(nomeAba);
        if (sheet == null) {
            sheet = workbook.createSheet(nomeAba);
            Row row = sheet.createRow(0);
            for (int i = 0; i < cabecalhos.length; i++) {
                row.createCell(i).setCellValue(cabecalhos[i]);
            }
        }
    }

    private Sheet sheet(String nome) {
        return workbook.getSheet(nome);
    }

    private int proximoId(Sheet sheet) {
        int lastRow = sheet.getLastRowNum();
        if (lastRow == 0 && sheet.getRow(0) == null) return 1;
        if (lastRow == 0 && sheet.getRow(0) != null && sheet.getPhysicalNumberOfRows() == 1) return 1;

        int max = 0;
        for (int i = 1; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getCell(0) != null) {
                try {
                    int id = (int) row.getCell(0).getNumericCellValue();
                    if (id > max) max = id;
                } catch (Exception ignored) {
                }
            }
        }
        return max + 1;
    }

    private void salvar() throws IOException {
        try (FileOutputStream fos = new FileOutputStream(ARQUIVO)) {
            workbook.write(fos);
        }
    }

    public void fechar() throws IOException {
        workbook.close();
    }

    public int inserirUsuario(Usuario u) throws IOException {
        if (cpfExiste(u.getCpf())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        if (emailExiste(u.getEmail())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        if (loginExiste(u.getLogin())) {
            throw new IllegalArgumentException("Login já cadastrado.");
        }

        Sheet sheet = sheet("usuarios");
        int id = proximoId(sheet);
        Row row = sheet.createRow(sheet.getLastRowNum() + 1);

        row.createCell(0).setCellValue(id);
        row.createCell(1).setCellValue(u.getNomeCompleto());
        row.createCell(2).setCellValue(u.getCpf());
        row.createCell(3).setCellValue(u.getEmail());
        row.createCell(4).setCellValue(u.getCargo());
        row.createCell(5).setCellValue(u.getLogin());
        row.createCell(6).setCellValue(u.getSenha());
        row.createCell(7).setCellValue(u.getPerfil().name());

        salvar();
        return id;
    }

    public int inserirProjeto(Projeto p) throws IOException {
        Sheet sheet = sheet("projetos");
        int id = proximoId(sheet);
        Row row = sheet.createRow(sheet.getLastRowNum() + 1);

        row.createCell(0).setCellValue(id);
        row.createCell(1).setCellValue(p.getNome());
        row.createCell(2).setCellValue(p.getDescricao());
        row.createCell(3).setCellValue(p.getDataInicio() != null ? p.getDataInicio().format(FORMATTER) : "");
        row.createCell(4).setCellValue(p.getDataTerminoPrevista() != null ? p.getDataTerminoPrevista().format(FORMATTER) : "");
        row.createCell(5).setCellValue(p.getStatus().name());
        row.createCell(6).setCellValue(p.getGerenteResponsavelId());

        salvar();
        return id;
    }

    public int inserirEquipe(Equipe e) throws IOException {
        Sheet sheet = sheet("equipes");
        int id = proximoId(sheet);
        Row row = sheet.createRow(sheet.getLastRowNum() + 1);

        row.createCell(0).setCellValue(id);
        row.createCell(1).setCellValue(e.getNome());
        row.createCell(2).setCellValue(e.getDescricao());

        salvar();
        return id;
    }

    public void vincularUsuarioNaEquipe(int equipeId, int usuarioId) throws IOException {
        Sheet sheet = sheet("equipe_membros");
        Row row = sheet.createRow(sheet.getLastRowNum() + 1);
        row.createCell(0).setCellValue(equipeId);
        row.createCell(1).setCellValue(usuarioId);
        salvar();
    }

    public void vincularProjetoNaEquipe(int equipeId, int projetoId) throws IOException {
        Sheet sheet = sheet("equipe_projetos");
        Row row = sheet.createRow(sheet.getLastRowNum() + 1);
        row.createCell(0).setCellValue(equipeId);
        row.createCell(1).setCellValue(projetoId);
        salvar();
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        Sheet sheet = sheet("usuarios");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Usuario u = montarUsuario(row);
            if (u != null) lista.add(u);
        }
        return lista;
    }

    public Usuario buscarUsuarioPorLogin(String login) {
        Sheet sheet = sheet("usuarios");
        if (sheet == null) return null;

        String loginBusca = login == null ? "" : login.trim();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String loginSalvo = getString(row.getCell(5));

            if (loginSalvo.equalsIgnoreCase(loginBusca)) {
                return montarUsuario(row);
            }
        }

        return null;
    }

    public Usuario validarLogin(String login, String senha) {
        Usuario usuario = buscarUsuarioPorLogin(login);

        if (usuario == null) {
            return null;
        }

        if (usuario.getSenha().equals(senha)) {
            return usuario;
        }

        return null;
    }

    public Usuario buscarUsuarioPorEmailECpf(String email, String cpf) {

        for (Usuario usuario : listarUsuarios()) {

            if (usuario.getEmail().equalsIgnoreCase(email)
                    && usuario.getCpf().equals(cpf)) {

                return usuario;
            }
        }

        return null;
    }

    public boolean cpfExiste(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return false;
        }

        for (Usuario usuario : listarUsuarios()) {
            if (cpf.trim().equals(usuario.getCpf())) {
                return true;
            }
        }

        return false;
    }

    public boolean emailExiste(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        for (Usuario usuario : listarUsuarios()) {
            if (email.trim().equalsIgnoreCase(usuario.getEmail())) {
                return true;
            }
        }

        return false;
    }

    public boolean loginExiste(String login) {
        if (login == null || login.isBlank()) {
            return false;
        }

        return buscarUsuarioPorLogin(login) != null;
    }

    public void alterarPerfil(int idUsuario, Perfil novoPerfil) throws IOException {

        Sheet sheet = sheet("usuarios");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);

            if (row == null) {
                continue;
            }

            int id = (int) row.getCell(0).getNumericCellValue();

            if (id == idUsuario) {

                row.getCell(7).setCellValue(novoPerfil.name());

                salvar();

                return;
            }
        }
    }
    
    public List<Usuario> listarAdministradores() {

        List<Usuario> admins = new ArrayList<>();

        for (Usuario usuario : listarUsuarios()) {

            if (usuario.getPerfil() == Perfil.ADMINISTRADOR) {
                admins.add(usuario);
            }
        }

        return admins;
    }
    
    public boolean removerAdministrador(int idUsuario) throws IOException {

        Sheet sheet = sheet("usuarios");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);

            if (row == null || row.getCell(0) == null) {
                continue;
            }

            int id = (int) row.getCell(0).getNumericCellValue();

            if (id == idUsuario) {

                int ultimaLinha = sheet.getLastRowNum();

                if (i < ultimaLinha) {

                    sheet.shiftRows(
                            i + 1,
                            ultimaLinha,
                            -1
                    );

                } else {

                    Row ultima = sheet.getRow(i);

                    if (ultima != null) {
                        sheet.removeRow(ultima);
                    }
                }

                salvar();

                return true;
            }
        }

        return false;
    }
    public List<Usuario> listarColaboradores() {

        List<Usuario> colaboradores = new ArrayList<>();

        for (Usuario usuario : listarUsuarios()) {

            if (usuario.getPerfil() == Perfil.COLABORADOR) {
                colaboradores.add(usuario);
            }
        }

        return colaboradores;
    }
    
    public List<Projeto> listarProjetos() {
        List<Projeto> lista = new ArrayList<>();
        Sheet sheet = sheet("projetos");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Projeto p = new Projeto();
            p.setId((int) row.getCell(0).getNumericCellValue());
            p.setNome(getString(row.getCell(1)));
            p.setDescricao(getString(row.getCell(2)));

            String di = getString(row.getCell(3));
            String dt = getString(row.getCell(4));
            if (!di.isEmpty()) p.setDataInicio(LocalDate.parse(di, FORMATTER));
            if (!dt.isEmpty()) p.setDataTerminoPrevista(LocalDate.parse(dt, FORMATTER));

            p.setStatus(StatusProjeto.valueOf(getString(row.getCell(5))));
            p.setGerenteResponsavelId((int) row.getCell(6).getNumericCellValue());
            lista.add(p);
        }
        return lista;
    }

    public List<Equipe> listarEquipes() {
        List<Equipe> lista = new ArrayList<>();
        Sheet sheet = sheet("equipes");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Equipe e = new Equipe();
            e.setId((int) row.getCell(0).getNumericCellValue());
            e.setNome(getString(row.getCell(1)));
            e.setDescricao(getString(row.getCell(2)));
            lista.add(e);
        }
        return lista;
    }

    private Usuario montarUsuario(Row row) {

        if (row == null) {
            return null;
        }

        Cell idCell = row.getCell(0);

        if (idCell == null) {
            return null;
        }

        Usuario u = new Usuario();

        u.setId((int) idCell.getNumericCellValue());
        u.setNomeCompleto(getString(row.getCell(1)));
        u.setCpf(getString(row.getCell(2)));
        u.setEmail(getString(row.getCell(3)));
        u.setCargo(getString(row.getCell(4)));
        u.setLogin(getString(row.getCell(5)));
        u.setSenha(getString(row.getCell(6)));

        String perfilTexto = getString(row.getCell(7));

        if (!perfilTexto.isEmpty()) {
            u.setPerfil(Perfil.valueOf(perfilTexto));
        }

        return u;
    }

    private String getString(Cell cell) {
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }
    public boolean alterarSenha(int idUsuario, String novaSenha) throws IOException {

        Sheet sheet = sheet("usuarios");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);

            if (row == null) {
                continue;
            }

            int id = (int) row.getCell(0).getNumericCellValue();

            if (id == idUsuario) {

                row.getCell(6).setCellValue(novaSenha);

                salvar();

                return true;
            }
        }

        return false;
    }
}