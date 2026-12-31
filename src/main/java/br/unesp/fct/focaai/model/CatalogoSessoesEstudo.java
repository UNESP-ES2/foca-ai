package br.unesp.fct.focaai.model;

import br.unesp.fct.focaai.Json.ControladorContagem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.time.LocalDateTime;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class CatalogoSessoesEstudo {

	private ArrayList<SessaoEstudo> sessoesDeEstudo = new ArrayList<>();

	private ArrayList<SessaoEstudo> sessoesPendentes = new ArrayList<>();

	private final File arquivoJson;
	private final ObjectMapper objectMapper;


	public CatalogoSessoesEstudo() {
		this("src/main/java/br/unesp/fct/focaai/Json");
	}

	public CatalogoSessoesEstudo(String caminhoPacote) {
		File pastaDiretorio = new File(caminhoPacote);
		arquivoJson = new File(pastaDiretorio, "sessoes.json");

		this.objectMapper = new ObjectMapper();
		this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

		carregarJson();
	}


	public Boolean verificarConflito(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		return verificarConflito(data, horaInicio, horaFim, -1);
	}

	// RF5.9 e RF5.9.1: verifica conflito com outras sessões e com compromissos acadêmicos
	public Boolean verificarConflito(LocalDate data, LocalTime horaInicio, LocalTime horaFim, int idSessaoIgnorada) {
		carregarJson();
		String dataStr = data.toString();

		// 1. Sobreposição com outra sessão de estudo
		for (SessaoEstudo s : sessoesDeEstudo) {
			if (s.getIdSessao() == idSessaoIgnorada) {
				continue; // desconsidera a própria sessão em edição (CUE18 passo 6)
			}
			if (s.getData() != null && s.getData().equals(dataStr)) {
				boolean sobrepoe = horaInicio.isBefore(LocalTime.parse(s.getHorarioTermino()))
						&& horaFim.isAfter(LocalTime.parse(s.getHorarioInicio()));
				if (sobrepoe) {
					return true;
				}
			}
		}

		// 2. Conflito com compromisso acadêmico na mesma data (RF5.9.1: inicio <= horarioComp < fim)
		CatalogoCompromisso catCompromisso = new CatalogoCompromisso();
		for (Compromisso comp : catCompromisso.recuperarCompromissos()) {
			if (comp.getData() != null && comp.getData().equals(dataStr) && comp.getHorario() != null) {
				LocalTime horaComp = LocalTime.parse(comp.getHorario());
				if (!horaComp.isBefore(horaInicio) && horaComp.isBefore(horaFim)) {
					return true;
				}
			}
		}

		return false;
	}

	public SessaoEstudo registrarSessaoAgendada(int idDisciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		carregarJson();

		ControladorContagem controladorContagem = new ControladorContagem();
		int id = controladorContagem.encontrarId("Sessao");

		SessaoEstudo s = new SessaoEstudo(id, data, horaInicio, horaFim, idDisciplina, idConteudo, materiais);

		sessoesDeEstudo.add(s);

		salvarJson();

		return s;
	}

	public ArrayList<SessaoEstudo> consultarSessoesPendentes() {
		carregarJson();

		ArrayList<SessaoEstudo> retorno = new ArrayList<>();

		for(SessaoEstudo s: sessoesDeEstudo){
			if (s.getEstado() == EstadoSessaoEstudo.Pendente){
				retorno.add(s);
			}
		}

		return retorno;
	}

	// TODO: próxima sprint (registros) tem informações adicionais nesse método
	public void validarSessao(int idSessao, int duracaoReal, ArrayList<RegistroEstudoMaterial> registrosMateriais, ArrayList<NivelAssimilacao> niveisAssimilacao) {
		carregarJson();

		for (SessaoEstudo s : sessoesDeEstudo) {
			if (s.getIdSessao() == idSessao && s.getEstado() == EstadoSessaoEstudo.Pendente) {
				s.setEstado(EstadoSessaoEstudo.Validada);
				break;
			}
		}

		// ===================== PRÓXIMA SPRINT - REGISTROS =====================

		// Criar o registro da sessão com a duração real (RF6.23)
		// RegistroSessaoEstudo registroSessao = new RegistroSessaoEstudo(
		//     gerarNovoId(), idSessao, duracaoReal, LocalDateTime.now()
		// );

		// Registrar os dados de cada material selecionado como estudado (RF6.23.1)
		// for (int i = 0; i < registrosMateriais.size(); i++) {
		//     RegistroEstudoMaterial registro = registrosMateriais.get(i);
		//     NivelAssimilacao nivel = niveisAssimilacao.get(i);
		//     registro.setNivelAssimilacao(nivel);
		//     registroSessao.adicionarRegistroMaterial(registro);
		// }

		// Salvar o registro da sessão no catálogo (RF6.23)
		// CatalogoRegistrosEstudo catalogoRegistros = new CatalogoRegistrosEstudo();
		// catalogoRegistros.adicionarRegistro(registroSessao);

		// Atualizar o nível de assimilação vigente de cada material afetado (RF6.26.1)
		// catalogoMateriais catalogoMat = new catalogoMateriais();
		// for (RegistroEstudoMaterial registro : registrosMateriais) {
		//     Material material = catalogoMat.buscarMaterialPorId(registro.getIdMaterial());
		//     material.setNivelAssimilacao(niveisAssimilacao.get(registrosMateriais.indexOf(registro)));
		// }

		// ===================== PRÓXIMA SPRINT - REGISTROS =====================

		// Recalcular percentual de conclusão e status de domínio do conteúdo (RF2.10.3 e RF6.24.1)
		// (também depende de registros — próxima sprint)
		// CatalogoConteudos catalogoConteudos = new CatalogoConteudos();
		// catalogoMateriais catalogoMat = new catalogoMateriais();
		// int idConteudo = sessao.getIdConteudo();
		// ArrayList<Material> materiaisConteudo = catalogoMat.listarMateriais(idConteudo);
		// Conteudo conteudo = catalogoConteudos.buscarConteudoPorId(idConteudo);
		// conteudo.calcularPercentualConclusao(materiaisConteudo);
		// conteudo.atualizarStatusDominio(materiaisConteudo);

		// Retirar da fila de pendências e marcar como validada (RF6.23.2)


		salvarJson();
	}

	public void atualizarSessao(int idSessao, int idDisciplina, int idConteudo, ArrayList<Material> materiais, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
		carregarJson();

		for (SessaoEstudo s: sessoesDeEstudo){
			if (s.getIdSessao() == idSessao){

				s.editarSessao(idSessao, idDisciplina, idConteudo, materiais, data, horaInicio, horaFim);
			}
		}


		salvarJson();
	}

	// função auxiliar
	// desvincula o material de sesses com outros materiais e exclui sessoes em que ele era o único
	public ArrayList<Integer> desvincularOuExcluirSessoesDoMaterial(int idMaterial) {
		carregarJson();

		ArrayList<Integer> sessoesExcluidas = new ArrayList<>();
		boolean alterou = false;

		java.util.Iterator<SessaoEstudo> it = sessoesDeEstudo.iterator();
		while (it.hasNext()) {
			SessaoEstudo s = it.next();
			if (s.getMateriais() == null) continue;

			boolean possuiMaterial = false;
			for (Material m : s.getMateriais()) {
				if (m.getIdMaterial() == idMaterial) {
					possuiMaterial = true;
					break;
				}
			}

			if (possuiMaterial) {
				if (s.getMateriais().size() == 1) {
					// Era o único material vinculado -> exclui a sessão em cascata
					sessoesExcluidas.add(s.getIdSessao());
					it.remove();
				} else {
					// Possui outros materiais -> apenas desvincula este material
					s.getMateriais().removeIf(m -> m.getIdMaterial() == idMaterial);
				}
				alterou = true;
			}
		}

		if (alterou) {
			salvarJson();
		}

		return sessoesExcluidas;
	}

	public void excluirSessao(int idSessao) {
		carregarJson();

		for (SessaoEstudo s: sessoesDeEstudo){
			if (s.getIdSessao() == idSessao){
				sessoesDeEstudo.remove(s);

				break;
			}
		}

		salvarJson();
	}

	public ArrayList<SessaoEstudo> recuperarSessoes() {
		carregarJson();
    	return sessoesDeEstudo;
	}

	public void verificarEIncluirSessoesEncerradasSemDuplicidade() {
		carregarJson();

		LocalDateTime agora = LocalDateTime.now();
		boolean alterou = false;

		for (SessaoEstudo s : sessoesDeEstudo) {
			// Só considera sessões ainda Agendadas (não duplica Pendentes nem mexe em Validadas)
			if (s.getEstado() == EstadoSessaoEstudo.Agendada) {
				LocalDate data = LocalDate.parse(s.getData());
				LocalTime horaTermino = LocalTime.parse(s.getHorarioTermino());
				LocalDateTime termino = LocalDateTime.of(data, horaTermino);

				// Horário de término atingido (agora >= termino)
				if (!agora.isBefore(termino)) {
					s.setEstado(EstadoSessaoEstudo.Pendente);
					alterou = true;
				}
			}
		}

		if (alterou) {
			salvarJson();
		}
	}

	public SessaoEstudo buscarSessao(int idSessao){
		carregarJson();

		for (SessaoEstudo s: sessoesDeEstudo){
			if (s.getIdSessao() == idSessao){
				return s;
			}
		}

		return null;
	}

	// tive que trocar pois ControladorSessoesEstudos.selecionarEdicaoSessao(idSessao) retorna SessaoEstudo e não Boolean
	public SessaoEstudo verificarStatusSessaoAgendada(int idSessao) {
		carregarJson();

		for (SessaoEstudo s: sessoesDeEstudo){
			if (s.getIdSessao() == idSessao){
				if (s.getEstado() == EstadoSessaoEstudo.Agendada){
					return s;
				}
				return null;
			}
		}

		return null;
	}

	public void salvarJson() {

		// cria um arquivo temporário na mesma pasta do arquivo oficial
		File arquivoTemp = new File(arquivoJson.getParent(), arquivoJson.getName() + ".tmp");

		try {
			//  escreve primeiro no arquivo temporário
			objectMapper.writeValue(arquivoTemp, this.sessoesDeEstudo);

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
				this.sessoesDeEstudo = objectMapper.readValue(arquivoJson, new TypeReference<ArrayList<SessaoEstudo>>() {});
			} catch (IOException e) {
				System.err.println("Erro ao carregar o arquivo JSON: " + e.getMessage());
				this.sessoesDeEstudo = new ArrayList<>();
			}
		}
	}

}
