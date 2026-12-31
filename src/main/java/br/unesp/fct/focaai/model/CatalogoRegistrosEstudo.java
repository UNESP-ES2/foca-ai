package br.unesp.fct.focaai.model;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import br.unesp.fct.focaai.Json.ControladorContagem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.time.LocalDateTime;

public class CatalogoRegistrosEstudo {

	private ArrayList<RegistroSessaoEstudo> registrosSessoes = new ArrayList<>();
    private ArrayList<RegistroEstudoMaterial> registrosMateriais = new ArrayList<>();

	private final File arquivoJson;
    private final ObjectMapper objectMapper;

	public CatalogoRegistrosEstudo() {
        this("src/main/java/br/unesp/fct/focaai/Json");
    }

    public CatalogoRegistrosEstudo(String caminhoPacote) {
        File pastaDiretorio = new File(caminhoPacote);
        this.arquivoJson = new File(pastaDiretorio, "registros_estudo.json");

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        carregarJson();
    }

    
    public Boolean validarQuantidadesMateriais(ArrayList<RegistroEstudoMaterial> registrosMateriais) {
        return validarRegistros(registrosMateriais);
    }

    
    public Boolean validarRegistros(ArrayList<RegistroEstudoMaterial> registrosMateriais) {
        if (registrosMateriais == null || registrosMateriais.isEmpty()) {
            return false;
        }

        carregarJson();
        catalogoMateriais catMateriais = new catalogoMateriais();

        for (RegistroEstudoMaterial r : registrosMateriais) {
            if (r == null) {
                return false;
            }

            Material material = catMateriais.buscarMaterialPorId(r.getIdMaterial());
            if (material == null || material.getTipo() == null) {
                return false;
            }

            String tipo = material.getTipo().trim();
            boolean isPratico = tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Pratico");
            boolean isTeorico = tipo.equalsIgnoreCase("Teórico") || tipo.equalsIgnoreCase("Teorico");

            if (isPratico) {
                int qtd = r.getQtdExerciciosRealizados();
                // 7b: inteiro de 0 a 1000 para exercícios
                if (qtd < 0 || qtd > 1000) {
                    return false;
                }
                // 7c: acumulado + atual não pode ultrapassar o total do material
                int jaRealizado = calcularTotalRealizadoPratico(r.getIdMaterial());
                if (jaRealizado + qtd > material.getQtdExercicios()) {
                    return false;
                }
            } else if (isTeorico) {
                int qtd = r.getQtdPaginasLidas();
                // 7b: inteiro de 0 a 2000 para páginas
                if (qtd < 0 || qtd > 2000) {
                    return false;
                }
                // 7c: acumulado + atual não pode ultrapassar o total do material
                int jaRealizado = calcularTotalRealizadoTeorico(r.getIdMaterial());
                if (jaRealizado + qtd > material.getQtdPaginas()) {
                    return false;
                }
            } else {
                return false;
            }
        }

        return true;
    }

    private int calcularTotalRealizadoPratico(int idMaterial) {
        int soma = 0;
        for (RegistroSessaoEstudo sessao : registrosSessoes) {
            if (sessao.getRegistrosMateriais() == null) continue;
            for (RegistroEstudoMaterial rm : sessao.getRegistrosMateriais()) {
                if (rm.getIdMaterial() == idMaterial) {
                    soma += rm.getQtdExerciciosRealizados();
                }
            }
        }
        return soma;
    }

    private int calcularTotalRealizadoTeorico(int idMaterial) {
        int soma = 0;
        for (RegistroSessaoEstudo sessao : registrosSessoes) {
            if (sessao.getRegistrosMateriais() == null) continue;
            for (RegistroEstudoMaterial rm : sessao.getRegistrosMateriais()) {
                if (rm.getIdMaterial() == idMaterial) {
                    soma += rm.getQtdPaginasLidas();
                }
            }
        }
        return soma;
    }

    public ArrayList<RegistroSessaoEstudo> recuperarRegistrosSessoes() {
        carregarJson();
        return registrosSessoes;
    }

    public ArrayList<RegistroEstudoMaterial> recuperarRegistrosMateriais() {
        carregarJson();
        ArrayList<RegistroEstudoMaterial> todos = new ArrayList<>();
        for (RegistroSessaoEstudo rs : registrosSessoes) {
            if (rs.getRegistrosMateriais() != null) {
                todos.addAll(rs.getRegistrosMateriais());
            }
        }
        
        this.registrosMateriais = todos;
        return todos;
    }

    
    public RegistroSessaoEstudo registrarEstudoSessao(int idSessao, int duracaoReal,
                                                      ArrayList<RegistroEstudoMaterial> registrosMateriais) {
        carregarJson();

        ControladorContagem controladorContagem = new ControladorContagem();
        int idRegistroSessao = controladorContagem.encontrarId("RegistroSessao");

        
        RegistroSessaoEstudo registroSessao = new RegistroSessaoEstudo(
                idRegistroSessao, idSessao, duracaoReal, LocalDateTime.now()
        );


        catalogoMateriais catMateriais = new catalogoMateriais();

        
        for (RegistroEstudoMaterial r : registrosMateriais) {
            int idRegistroMaterial = controladorContagem.encontrarId("RegistroMaterial");
            r.setIdRegistroMaterial(idRegistroMaterial);
            r.setIdRegistroSessao(idRegistroSessao);

            if (r.getDataRegistro() == null || r.getDataRegistro().isBlank()) {
                r.setDataRegistro(LocalDateTime.now().toString());
            }

           
            Material mat = catMateriais.buscarMaterialPorId(r.getIdMaterial());
            if (mat != null) {
                r.setTipoMaterial(mat.getTipo());
            }

            registroSessao.adicionarRegistroMaterial(r);
            this.registrosMateriais.add(r);
        }

        this.registrosSessoes.add(registroSessao);

        
        salvarJson();

        return registroSessao;
    }

    // TODO: implementar
    public ArrayList<Material> excluirRegistrosDaSessao(int idSessao) {
        return null;
    }

    // TODO: implementar
    public void excluirRegistrosDoMaterial(int idMaterial) {
    }

    public void salvarJson() {
        File arquivoTemp = new File(arquivoJson.getParent(), arquivoJson.getName() + ".tmp");

        try {
            objectMapper.writeValue(arquivoTemp, this.registrosSessoes);

            java.nio.file.Files.move(
                    arquivoTemp.toPath(),
                    arquivoJson.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE
            );

            System.out.println("Arquivo JSON de registros salvo com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao salvar o arquivo JSON de registros: " + e.getMessage());
            if (arquivoTemp.exists()) {
                arquivoTemp.delete();
            }
            throw new RuntimeException("Falha ao gravar registros de estudo.", e);
        }
    }

    public void carregarJson() {
        if (arquivoJson.exists() && arquivoJson.length() > 0) {
            try {
                this.registrosSessoes = objectMapper.readValue(
                        arquivoJson, new TypeReference<ArrayList<RegistroSessaoEstudo>>() {}
                );
            } catch (IOException e) {
                System.err.println("Erro ao carregar o arquivo JSON de registros: " + e.getMessage());
                this.registrosSessoes = new ArrayList<>();
            }
        }
    }
}