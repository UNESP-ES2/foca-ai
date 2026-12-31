package br.unesp.fct.focaai.model;

import br.unesp.fct.focaai.Json.ControladorContagem;
import br.unesp.fct.focaai.controller.ControladorConteudos;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class catalogoMateriais {

    private ArrayList<Material> materiais = new ArrayList<>();

    // atributos relacionados com o Json
    private final File arquivoJson;
    private final ObjectMapper objectMapper;

    // construtor de CatalogoDisciplinas para persistência
    public catalogoMateriais() {
        this("src/main/java/br/unesp/fct/focaai/Json");
    }
    
    public catalogoMateriais(String caminhoPacote) {
        File pastaDiretorio = new File(caminhoPacote);
        arquivoJson = new File(pastaDiretorio, "materiais.json");

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        carregarJson();
    }


    public Void cadastrarMaterial(String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
        carregarJson();

        return null;
    }

    public void listarMateriais() {

    }

    public ArrayList<Material> listarMateriais(int idConteudo) {
        carregarJson();

        ArrayList<Material> m = new ArrayList<>();

        for (Material l: materiais){
            if (l.getIdConteudo() == idConteudo){
                m.add(l);
            }
        }

        return m;
    }

    public Material buscarMaterialPorId(int idMaterial) {
        carregarJson();

        for (Material m : materiais) {
            if (m.getIdMaterial() == idMaterial) {
                return m;
            }
        }

        return null;
    }

    public void atualizarNivelAssimilacao(int idMaterial, NivelAssimilacao novoNivel) {
        carregarJson();

        for (Material m : materiais) {
            if (m.getIdMaterial() == idMaterial) {
                m.setNivelAssimilacao(novoNivel);
                break;
            }
        }

        salvarJson();
    }

    public void editarMaterial(int idMaterial, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
        carregarJson();
        for (Material m : materiais) {
            if (m.getIdMaterial() == idMaterial) {
                m.editarMaterial(titulo, tipo, qtdExercicios, qtdPaginas);
                break;
            }
        }
        salvarJson();
    }

    public void excluirMaterial(int idMaterial) {
        carregarJson();

        ControladorConteudos controladorConteudos = new ControladorConteudos();
        int idConteudo = -1;

        for (Material m: materiais){

            // encontrou o material
            if (m.getIdMaterial() == idMaterial){
                CatalogoConteudos catalogoConteudos = new CatalogoConteudos();

                // pega o id do conteúdo -> para recalcular percentual e atualizar status do domínio
                idConteudo = m.getIdConteudo();

                // remove
                materiais.remove(m);
                salvarJson();

                break;
            }
        }

        if (idConteudo == -1) {
            return; // material não encontrado
        }


        // recalculando percentual de conclusão do Conteúdo e atualizando o status de domínio
        CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
        ArrayList<Conteudo> conteudos = catalogoConteudos.getConteudos();
        ArrayList<Material> listaDeMateriais = listarMateriais(idConteudo);

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                c.calcularPercentualConclusao(listaDeMateriais);
                c.atualizarStatusDominio(listaDeMateriais);

                catalogoConteudos.salvarJson();
                break;
            }
        }
    }


    public Boolean verificarDuplicidadeTituloMaterial(String titulo, int idConteudo) {
        return verificarDuplicidadeTituloMaterial(titulo, idConteudo, -1);
    }

    public Boolean verificarDuplicidadeTituloMaterial(String titulo, int idConteudo, int idMaterialIgnorado) {
        carregarJson();
        if (titulo == null) return false;
        String tituloLimpo = titulo.trim();

        for (Material m : materiais) {
            if (m.getIdMaterial() == idMaterialIgnorado) continue;
            if (m.getIdConteudo() == idConteudo && m.getTitulo() != null
                    && m.getTitulo().trim().equalsIgnoreCase(tituloLimpo)) {
                return true;
            }
        }
        return false;
    }

    public Material buscarMaterial(String titulo) {
        carregarJson();

        for (Material m : materiais){
            if (m.getTitulo().equalsIgnoreCase(titulo)){
                return m;
            }
        }

        return null;
    }

    public Boolean confirmarEdicao() {
        return null;
    }

    public Boolean validarMateriais(int idConteudo, ArrayList<Material> m) {
        carregarJson();

        if (m == null || m.size() == 0){
            return false;
        }

        for (Material mats: m){

            if (mats.getIdConteudo() != idConteudo){
                return false;
            }


        }

        return true;
    }

    public void calcularNivelAssimilacao(int idMaterial) {
        carregarJson();

        CatalogoRegistrosEstudo catalogoRegistros = new CatalogoRegistrosEstudo();
        NivelAssimilacao nivelRecalculado = catalogoRegistros.buscarNivelAssimilacaoMaisRecente(idMaterial);

        for (Material m : materiais) {
            if (m.getIdMaterial() == idMaterial) {
                m.setNivelAssimilacao(nivelRecalculado);
                break;
            }
        }

        salvarJson();
    }

    public Material registrarMaterial(int idConteudo, String titulo, String tipo, int qtdExercicios, int qtdPaginas) {
        carregarJson();

        ControladorContagem controladorContagem = new ControladorContagem();

        int id = controladorContagem.encontrarId("Material");

        Material m = new Material(id, idConteudo, titulo, tipo, qtdExercicios, qtdPaginas);

        materiais.add(m);

        // salvando Material novo
        salvarJson();

        // calculando percentual de conclusão do Conteúdo e atualizar o status de domínio
        CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
        ArrayList<Conteudo> conteudos = catalogoConteudos.getConteudos();
        ArrayList<Material> listaDeMateriais = listarMateriais(idConteudo);

        for (Conteudo c: conteudos){
            if (c.getIdConteudo() == idConteudo){
                c.calcularPercentualConclusao(listaDeMateriais);
                c.atualizarStatusDominio(listaDeMateriais);

                catalogoConteudos.salvarJson();
                break;
            }
        }


        return m;
    }

    public Boolean verificarTotalMinimoRealizadoPratico(int idMaterial, int novoTotal) {
        CatalogoRegistrosEstudo catRegs = new CatalogoRegistrosEstudo();
        int jaRealizado = catRegs.calcularTotalRealizadoPratico(idMaterial);
        return novoTotal >= jaRealizado;
    }

    public Boolean verificarTotalMinimoRealizadoTeorico(int idMaterial, int novoTotal) {
        CatalogoRegistrosEstudo catRegs = new CatalogoRegistrosEstudo();
        int jaRealizado = catRegs.calcularTotalRealizadoTeorico(idMaterial);
        return novoTotal >= jaRealizado;
    }

    public void salvarJson() {

        // cria um arquivo temporário na mesma pasta do arquivo oficial
        File arquivoTemp = new File(arquivoJson.getParent(), arquivoJson.getName() + ".tmp");

        try {
            //  escreve primeiro no arquivo temporário
            objectMapper.writeValue(arquivoTemp, this.materiais);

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

    public void carregarJson(){
        if (arquivoJson.exists() && arquivoJson.length() > 0) {
            try {
                // le o JSON e joga para o arraylist
                this.materiais = objectMapper.readValue(arquivoJson, new TypeReference<ArrayList<Material>>() {});
            } catch (IOException e) {
                System.err.println("Erro ao carregar o arquivo JSON: " + e.getMessage());
                this.materiais = new ArrayList<>();
            }
        }
    }

}