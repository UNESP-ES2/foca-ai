package br.unesp.fct.focaai.model;

import br.unesp.fct.focaai.Json.ControladorContagem;

import java.util.ArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class CatalogoConteudos {

    private ArrayList<Conteudo> conteudos = new ArrayList<>();

    private final File arquivoJson;
    private final ObjectMapper objectMapper;

    public CatalogoConteudos() {
        this("src/main/java/br/unesp/fct/focaai/Json");
    }

    public CatalogoConteudos(String caminhoPacote) {
        File pastaDiretorio = new File(caminhoPacote);
        arquivoJson = new File(pastaDiretorio, "conteudos.json");

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        carregarJson();
    }

    public ArrayList<Conteudo> getConteudos() {
        return conteudos;
    }

    public void setConteudos(ArrayList<Conteudo> conteudos) {
        this.conteudos = conteudos;
    }

    public void criarConteudo(String nomeDisciplina, String titulo) {
        carregarJson();
        
        
        
    }

    public ArrayList listarConteudos() {
        carregarJson();
        return conteudos;
    }

    public void excluirConteudo(int idConteudo) {
        carregarJson();

        // RF2.16: impede exclusão se houver sessão vinculada ou se for único conteúdo de uma Prova
        if (Boolean.TRUE.equals(verificarVinculosConteudo(idConteudo))) {
            return;
        }

        // RF2.16.3.1: exclui todos os materiais vinculados ao conteúdo
        catalogoMateriais catMateriais = new catalogoMateriais();
        ArrayList<Material> mats = catMateriais.listarMateriais(idConteudo);
        for (Material m : mats) {
            catMateriais.excluirMaterial(m.getIdMaterial());
        }

        // RF2.16.3.3: desfaz vínculo com provas que possuem outros conteúdos associados
        CatalogoCompromisso catCompromisso = new CatalogoCompromisso();
        boolean alterouProvas = false;
        for (Compromisso comp : catCompromisso.recuperarCompromissos()) {
            if (comp.getTipo() == TipoCompromisso.Prova && comp.getConteudos() != null) {
                boolean removeu = comp.getConteudos().removeIf(c -> c.getIdConteudo() == idConteudo);
                if (removeu) {
                    alterouProvas = true;
                }
            }
        }
        if (alterouProvas) {
            catCompromisso.salvarJson();
        }

        // RF2.16.3: exclui o conteúdo
        conteudos.removeIf(c -> Objects.equals(c.getIdConteudo(), idConteudo));
        salvarJson();
    }

    public Boolean verificarDuplicidadeConteudo(int disciplina, String titulo) {
        return verificarDuplicidadeConteudo(disciplina, titulo, -1);
    }

    public Boolean verificarDuplicidadeConteudo(int disciplina, String titulo, int idConteudoIgnorado) {

        carregarJson();
        if (titulo == null || conteudos == null) return false;
        String tituloLimpo = titulo.trim();

        for (Conteudo c : conteudos) {
            if (c.getIdConteudo() == idConteudoIgnorado) continue;
            if (c.getIdDisciplina() == disciplina && c.getTitulo() != null
                    && c.getTitulo().trim().equalsIgnoreCase(tituloLimpo)) {
                return true;
            }
        }

        // nao existe
        return false;
    }

    public void calcularPercentualAtualizarStatus(int idConteudo, ArrayList<Material> mats){
        carregarJson();

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                c.calcularPercentualConclusao(mats);
                c.atualizarStatusDominio(mats);

                break;
            }
        }

        salvarJson();
    }

    public void registrarConteudo(int disciplina, String titulo) {
        carregarJson();

        ControladorContagem controladorContagem = new ControladorContagem();

        int id = controladorContagem.encontrarId("Conteudo");

        Conteudo c = new Conteudo(id, disciplina, titulo);

        conteudos.add(c);

        salvarJson();
    }

    public ArrayList<Conteudo> listarConteudosDisciplina(int disciplina) {
        carregarJson();

        ArrayList<Conteudo> retorno = new ArrayList<>();

        for (Conteudo c: conteudos){
            if (c.getIdDisciplina() == disciplina){
                retorno.add(c);
            }
        }

        return retorno;
    }

    public Conteudo buscarConteudo(int disciplina, String titulo) {
        carregarJson();

        for (Conteudo c: conteudos){
            if (c.getIdDisciplina() == disciplina && c.getTitulo().equalsIgnoreCase(titulo)){
                return c;
            }
        }

        return null;
    }

    public Conteudo buscarConteudo(int idConteudo){
        carregarJson();

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                return c;
            }
        }

        return null;
    }


    // TODO
    public int buscarDisciplina(int idConteudo){
        carregarJson();

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){

                return c.getIdDisciplina();
            }
        }

        return 0;
    }

    public void editarConteudo(int idConteudo, String novoTitulo) {
        carregarJson();

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                c.setTitulo(novoTitulo);
            }
        }

        salvarJson();
    }

    public Boolean verificarVinculosConteudo(int idConteudo) {
        carregarJson();

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                return c.verificarVinculosConteudo(idConteudo);
            }
        }

        // não encontrou o conteúdo
        return false;
    }

    public Boolean validarConteudo(int idConteudo, String disciplina) {
        carregarJson();
        
        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                CatalogoDisciplinas catalogoDisciplinas = new CatalogoDisciplinas();

                Disciplina d = catalogoDisciplinas.buscarDisciplina(disciplina);

                if (d != null && d.getIdDisciplina() == c.getIdDisciplina()){
                    return true;
                }
            }
        }

        return false;
    }

    // grava com integridade atômica -> evita que caso programa falhe, o disciplinas.json fique pela metade ou corrompido
    public void salvarJson() {

        // cria um arquivo temporário na mesma pasta do arquivo oficial
        File arquivoTemp = new File(arquivoJson.getParent(), arquivoJson.getName() + ".tmp");

        try {
            //  escreve primeiro no arquivo temporário
            objectMapper.writeValue(arquivoTemp, this.conteudos);

            //  substitui o arquivo original pelo temporário de forma atômica
            // o temp vira oficial
            java.nio.file.Files.move(
                    arquivoTemp.toPath(),
                    arquivoJson.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE
            );

            System.out.println("Arquivo JSON salvo com sucesso.");

        } catch (IOException e) {
            System.err.println("Erro ao salvar o arquivo JSON: " + e.getMessage());

            // se algo der errado -> limpa o temp
            if (arquivoTemp.exists()) {
                arquivoTemp.delete();
            }
        }
    }

    public void carregarJson() {
        if (arquivoJson.exists() && arquivoJson.length() > 0) {
            try {
                // le o JSON e joga para o arraylist
                this.conteudos = objectMapper.readValue(arquivoJson, new TypeReference<ArrayList<Conteudo>>() {
                });
            } catch (IOException e) {
                System.err.println("Erro ao carregar o arquivo JSON: " + e.getMessage());
                this.conteudos = new ArrayList<>();
            }
        }
    }

}
