package br.unesp.fct.focaai.model;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import br.unesp.fct.focaai.Json.ControladorContagem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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

    public int calcularTotalRealizadoPratico(int idMaterial) {
        carregarJson();
        int soma = 0;
        for (RegistroSessaoEstudo sessao : registrosSessoes) {
            if (sessao.getRegistrosMateriais() == null) continue;
            for (RegistroEstudoMaterial rm : sessao.getRegistrosMateriais()) {
                if (rm.getIdMaterial() == idMaterial && rm.getTipoMaterial() != null
                        && (rm.getTipoMaterial().equalsIgnoreCase("Prático") || rm.getTipoMaterial().equalsIgnoreCase("Pratico"))) {
                    soma += rm.getQtdExerciciosRealizados();
                }
            }
        }
        return soma;
    }

    public int calcularTotalRealizadoTeorico(int idMaterial) {
        carregarJson();
        int soma = 0;
        for (RegistroSessaoEstudo sessao : registrosSessoes) {
            if (sessao.getRegistrosMateriais() == null) continue;
            for (RegistroEstudoMaterial rm : sessao.getRegistrosMateriais()) {
                if (rm.getIdMaterial() == idMaterial && rm.getTipoMaterial() != null
                        && (rm.getTipoMaterial().equalsIgnoreCase("Teórico") || rm.getTipoMaterial().equalsIgnoreCase("Teorico"))) {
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

    public NivelAssimilacao buscarNivelAssimilacaoMaisRecente(int idMaterial) {
        carregarJson();

        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
        Map<Integer, SessaoEstudo> sessoesPorId = new HashMap<>();
        for (SessaoEstudo s : catSessoes.recuperarSessoes()) {
            sessoesPorId.put(s.getIdSessao(), s);
        }

        NivelAssimilacao nivelMaisRecente = NivelAssimilacao.NaoCompreendido;
        LocalDateTime maiorDataAgendada = null;
        LocalDateTime maiorDataValidacao = null;

        for (RegistroSessaoEstudo rs : registrosSessoes) {
            if (rs.getRegistrosMateriais() == null) continue;

            SessaoEstudo sessao = sessoesPorId.get(rs.getIdSessao());
            LocalDateTime dataValidacao = (rs.getDataValidacao() != null && !rs.getDataValidacao().isBlank())
                    ? LocalDateTime.parse(rs.getDataValidacao())
                    : LocalDateTime.MIN;

            LocalDateTime dataAgendada;
            if (sessao != null && sessao.getData() != null && sessao.getHorarioInicio() != null) {
                dataAgendada = LocalDateTime.of(
                        LocalDate.parse(sessao.getData()),
                        LocalTime.parse(sessao.getHorarioInicio())
                );
            } else {
                dataAgendada = dataValidacao;
            }

            for (RegistroEstudoMaterial rm : rs.getRegistrosMateriais()) {
                if (rm.getIdMaterial() == idMaterial && rm.getNivelAssimilacao() != null) {
                    boolean ehMaisRecente = (maiorDataAgendada == null)
                            || dataAgendada.isAfter(maiorDataAgendada)
                            || (dataAgendada.isEqual(maiorDataAgendada) && dataValidacao.isAfter(maiorDataValidacao));

                    if (ehMaisRecente) {
                        maiorDataAgendada = dataAgendada;
                        maiorDataValidacao = dataValidacao;
                        nivelMaisRecente = rm.getNivelAssimilacao();
                    }
                }
            }
        }

        return nivelMaisRecente;
    }

    public ArrayList<Material> excluirRegistrosDaSessao(int idSessao) {
        carregarJson();

        ArrayList<Material> materiaisAfetados = new ArrayList<>();
        Set<Integer> idsAdicionados = new HashSet<>();
        catalogoMateriais catMateriais = new catalogoMateriais();

        for (RegistroSessaoEstudo rs : registrosSessoes) {
            if (rs.getIdSessao() == idSessao && rs.getRegistrosMateriais() != null) {
                for (RegistroEstudoMaterial rm : rs.getRegistrosMateriais()) {
                    if (idsAdicionados.add(rm.getIdMaterial())) {
                        Material m = catMateriais.buscarMaterialPorId(rm.getIdMaterial());
                        if (m != null) {
                            materiaisAfetados.add(m);
                        }
                    }
                }
            }
        }

        registrosSessoes.removeIf(rs -> rs.getIdSessao() == idSessao);
        salvarJson();

        return materiaisAfetados;
    }

    
    public void excluirRegistrosDoMaterial(int idMaterial) {
        carregarJson();

        for (RegistroSessaoEstudo rs : registrosSessoes) {
            rs.removerRegistroMaterial(idMaterial);
        }

        salvarJson();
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