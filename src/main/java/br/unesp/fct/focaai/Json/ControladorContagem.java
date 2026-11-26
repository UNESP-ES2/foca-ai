/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.unesp.fct.focaai.Json;

import br.unesp.fct.focaai.Json.ContagemJSON;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import br.unesp.fct.focaai.model.Disciplina;
import java.util.ArrayList;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
/**
 *
 * @author Cauan
 */
public class ControladorContagem {

    private final File arquivoJson;
    private final ObjectMapper objectMapper;

    // nome, quantidade
    // exemplo: conteudo - 3
    private ArrayList<ContagemJSON> contagens = new ArrayList<>();

    public ControladorContagem() {
        this("src/main/java/br/unesp/fct/focaai/Json");
    }

    public ControladorContagem(String caminhoPacote) {
        File pastaDiretorio = new File(caminhoPacote);
        arquivoJson = new File(pastaDiretorio, "contagem.json");

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        carregarJson();
    }

    public void existeEsseTipo(String tipo){
        carregarJson();
        
        for (ContagemJSON cont : contagens) {
            if (cont.getNome().equals(tipo)) {
                return;
            }
        }
        
        contagens.add(new ContagemJSON(tipo, 0));
        
        salvarJson();
    }
    
    public int encontrarId(String tipo) {
        carregarJson();
        
        existeEsseTipo(tipo);
        
        int id = 1;

        for (ContagemJSON cont : contagens) {

            if (cont.getNome().equals(tipo)) {
                id = cont.getContagem() + 1;

                cont.setContagem(cont.getContagem() + 1);
                salvarJson();
            }
        }
        return id;
    }

    public ArrayList<ContagemJSON> getContagens() {
        carregarJson();
        return contagens;
    }

    public void setContagens(ArrayList<ContagemJSON> contagens) {
        this.contagens = contagens;
    }

    // grava com integridade atômica -> evita que caso programa falhe, o disciplinas.json fique pela metade ou corrompido
    public void salvarJson() {

        // cria um arquivo temporário na mesma pasta do arquivo oficial
        File arquivoTemp = new File(arquivoJson.getParent(), arquivoJson.getName() + ".tmp");

        try {
            //  escreve primeiro no arquivo temporário
            objectMapper.writeValue(arquivoTemp, this.contagens);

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
                this.contagens = objectMapper.readValue(arquivoJson, new TypeReference<ArrayList<ContagemJSON>>() {
                });
            } catch (IOException e) {
                System.err.println("Erro ao carregar o arquivo JSON: " + e.getMessage());
                this.contagens = new ArrayList<>();
            }
        }
    }

}
