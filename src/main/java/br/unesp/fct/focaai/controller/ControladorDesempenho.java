package br.unesp.fct.focaai.controller;

import br.unesp.fct.focaai.model.*;
import br.unesp.fct.focaai.view.IndicadoresDesempenho;

import java.time.LocalDate;
import java.util.*;

public class ControladorDesempenho {

	private CatalogoSessoesEstudo catalogoSessoesEstudo;

	private CatalogoRegistrosEstudo catalogoRegistrosEstudo;

	private CatalogoDisciplinas catalogoDisciplinas;

	private CatalogoConteudos catalogoConteudos;

	private IndicadoresDesempenho[] indicadoresDesempenho;

	public ArrayList<Disciplina> carregarFiltrosDesempenho() {
		CatalogoDisciplinas d = new CatalogoDisciplinas();

		return d.listarDisciplinas();
	}

	public IndicadoresDesempenho gerarIndicadoresDesempenho(PeriodoAnalise periodo, String filtroDisciplina) {

		catalogoSessoesEstudo = new CatalogoSessoesEstudo();
		ArrayList<SessaoEstudo> sessoes = new ArrayList<>(catalogoSessoesEstudo.recuperarSessoes());


		catalogoRegistrosEstudo = new CatalogoRegistrosEstudo();
		ArrayList<RegistroSessaoEstudo> registrosSessoes = new ArrayList<>(catalogoRegistrosEstudo.recuperarRegistrosSessoes());
		ArrayList<RegistroEstudoMaterial> registrosMateriais = new ArrayList<>(catalogoRegistrosEstudo.recuperarRegistrosMateriais());


		catalogoDisciplinas = new CatalogoDisciplinas();
		ArrayList<Disciplina> disciplinas = new ArrayList<>(catalogoDisciplinas.listarDisciplinas());


		catalogoConteudos = new CatalogoConteudos();
		ArrayList<Conteudo> conteudos = new ArrayList<>(catalogoConteudos.listarConteudos());

		// filtra as listas conforme período e disciplina
		filtrarRegistrosResgatados(periodo, filtroDisciplina, sessoes, registrosSessoes, disciplinas, conteudos);

		//nota do diagrama no passo 1.1.6: sem registros validados -> zera indicadores e inibe gráficos
		if (registrosSessoes.isEmpty()) {
			IndicadoresDesempenho vazio = new IndicadoresDesempenho(periodo, filtroDisciplina, 0, 0, 0);
			vazio.setPossuiRegistros(false);
			return vazio;
		}

		// mantem apenas os registros de materiais pertencentes às sessões filtradas
		Set<Integer> idsRegistrosSessoesFiltrados = new HashSet<>();
		for (RegistroSessaoEstudo rs : registrosSessoes) {
			idsRegistrosSessoesFiltrados.add(rs.getIdRegistroSessao());
		}
		registrosMateriais.removeIf(rm -> !idsRegistrosSessoesFiltrados.contains(rm.getIdRegistroSessao()));

		// calcula tempo total, exercícios e páginas
		IndicadoresDesempenho indicadores = calcularIndicadoresNumericos(registrosSessoes, registrosMateriais);
		indicadores.setPeriodo(periodo);
		indicadores.setFiltroDisciplina(filtroDisciplina);

		// dados dos gráficos
		IndicadoresDesempenho dadosGraficos = gerarDadosGraficos(registrosSessoes, sessoes, disciplinas, conteudos);
		indicadores.setTempoPorDisciplina(dadosGraficos.getTempoPorDisciplina());
		indicadores.setConteudosPorDominioEDisciplina(dadosGraficos.getConteudosPorDominioEDisciplina());

		return indicadores;
	}

	public IndicadoresDesempenho calcularIndicadoresNumericos(ArrayList<RegistroSessaoEstudo> registrosSessoes, ArrayList<RegistroEstudoMaterial> registrosMateriais) {
		int tempoTotalMinutos = 0;

		// conta quantidade de tempo
		for (RegistroSessaoEstudo rs : registrosSessoes) {
			tempoTotalMinutos += rs.getDuracaoRealMinutos();
		}

		int totalExercicios = 0;
		int totalPaginasLidas = 0;

		for (RegistroEstudoMaterial rm : registrosMateriais) {
			if (rm == null || rm.getTipoMaterial() == null) {
				continue;
			}
			String tipo = rm.getTipoMaterial().trim();

			// conta quantidade de exs
			if (tipo.equalsIgnoreCase("Prático") || tipo.equalsIgnoreCase("Pratico")) {
				totalExercicios += rm.getQtdExerciciosRealizados();
			}

			// quanto quantidade de pags
			else if (tipo.equalsIgnoreCase("Teórico") || tipo.equalsIgnoreCase("Teorico")) {
				totalPaginasLidas += rm.getQtdPaginasLidas();
			}
		}

		return new IndicadoresDesempenho(null, null, tempoTotalMinutos, totalExercicios, totalPaginasLidas);
	}

	public IndicadoresDesempenho gerarDadosGraficos(ArrayList<RegistroSessaoEstudo> registrosSessoes,
													ArrayList<SessaoEstudo> sessoes,
													ArrayList<Disciplina> disciplinas,
													ArrayList<Conteudo> conteudos) {


		// mapeia idDisciplina -> nomeDisciplina e inicializa graficos com 0
		Map<Integer, String> nomesPorId = new HashMap<>();
		Map<String, Integer> tempoPorDisciplina = new LinkedHashMap<>();
		Map<String, Map<StatusDominio, Integer>> conteudosPorDominioEDisciplina = new LinkedHashMap<>();

		for (Disciplina d : disciplinas) {
			nomesPorId.put(d.getIdDisciplina(), d.getNome());
			tempoPorDisciplina.put(d.getNome(), 0); // garante 0 na visão consolidada

			Map<StatusDominio, Integer> contagemStatus = new LinkedHashMap<>();
			contagemStatus.put(StatusDominio.NaoCompreendido, 0);
			contagemStatus.put(StatusDominio.Revisar, 0);
			contagemStatus.put(StatusDominio.Concluido, 0);
			conteudosPorDominioEDisciplina.put(d.getNome(), contagemStatus);
		}

		// mapeia idSessao -> idDisciplina
		Map<Integer, Integer> disciplinaPorSessao = new HashMap<>();
		for (SessaoEstudo s : sessoes) {
			disciplinaPorSessao.put(s.getIdSessao(), s.getIdDisciplina());
		}

		// soma tempo total de estudo por disciplina no período
		for (RegistroSessaoEstudo rs : registrosSessoes) {
			Integer idDisc = disciplinaPorSessao.get(rs.getIdSessao());
			if (idDisc != null) {
				String nomeDisc = nomesPorId.get(idDisc);
				if (nomeDisc != null) {
					tempoPorDisciplina.put(nomeDisc, tempoPorDisciplina.get(nomeDisc) + rs.getDuracaoRealMinutos());
				}
			}
		}

		// conta conteúdos por status de domínio vigente em cada disciplina
		for (Conteudo c : conteudos) {
			String nomeDisc = nomesPorId.get(c.getIdDisciplina());
			if (nomeDisc != null && conteudosPorDominioEDisciplina.containsKey(nomeDisc)) {
				StatusDominio status = (c.getStatusDominio() != null)
						? c.getStatusDominio()
						: StatusDominio.NaoCompreendido;
				Map<StatusDominio, Integer> mapaStatus = conteudosPorDominioEDisciplina.get(nomeDisc);
				mapaStatus.put(status, mapaStatus.get(status) + 1);
			}
		}

		IndicadoresDesempenho dados = new IndicadoresDesempenho(null, null, 0, 0, 0);
		dados.setTempoPorDisciplina(tempoPorDisciplina);
		dados.setConteudosPorDominioEDisciplina(conteudosPorDominioEDisciplina);
		return dados;
	}


	// função auxiliar
	private boolean isFiltroDisciplinaEspecifica(String filtroDisciplina) {
		if (filtroDisciplina == null || filtroDisciplina.trim().isEmpty()) {
			return false;
		}
		
		String f = filtroDisciplina.trim();
		return !f.equalsIgnoreCase("Todas") && !f.equalsIgnoreCase("Todas as disciplinas");
	}


	public void filtrarRegistrosResgatados(PeriodoAnalise periodo, String filtroDisciplina, ArrayList<SessaoEstudo> sessoesEstudo, ArrayList<RegistroSessaoEstudo> registrosSessoes, ArrayList<Disciplina> disciplinas, ArrayList<Conteudo> conteudos) {
		LocalDate hoje = LocalDate.now();
		LocalDate[] intervalo = calcularIntervaloPeriodo(periodo, hoje);
		LocalDate dataInicio = intervalo[0];
		LocalDate dataFim = intervalo[1];

		boolean filtrarUmaDisciplina = isFiltroDisciplinaEspecifica(filtroDisciplina);
		Integer idDisciplinaFiltrada = null;

		if (filtrarUmaDisciplina) {
			for (Disciplina d : disciplinas) {
				if (d.getNome() != null && d.getNome().trim().equalsIgnoreCase(filtroDisciplina.trim())) {
					idDisciplinaFiltrada = d.getIdDisciplina();
					break;
				}
			}
			// se a disciplina filtrada não existe -> limpa tudo
			if (idDisciplinaFiltrada == null) {
				sessoesEstudo.clear();
				registrosSessoes.clear();
				disciplinas.clear();
				conteudos.clear();
				return;
			}

			final int idAlvo = idDisciplinaFiltrada;
			disciplinas.removeIf(d -> d.getIdDisciplina() != idAlvo);
			conteudos.removeIf(c -> c.getIdDisciplina() != idAlvo);
		}

		// mantem apenas sessões validadas cuja data agendada pertença ao periodo e a disciplina
		final Integer idDisc = idDisciplinaFiltrada;
		sessoesEstudo.removeIf(s -> {
			if (s == null || s.getEstado() != EstadoSessaoEstudo.Validada || s.getData() == null) {
				return true;
			}
			if (idDisc != null && s.getIdDisciplina() != idDisc) {
				return true;
			}
			LocalDate dataAgendada = LocalDate.parse(s.getData());
			return dataAgendada.isBefore(dataInicio) || dataAgendada.isAfter(dataFim);
		});

		// mantem apenas registros de sessões que pertencem às sessões válidas filtradas
		Set<Integer> idsSessoesValidas = new HashSet<>();
		for (SessaoEstudo s : sessoesEstudo) {
			idsSessoesValidas.add(s.getIdSessao());
		}
		registrosSessoes.removeIf(rs -> rs == null || !idsSessoesValidas.contains(rs.getIdSessao()));
	}

	// funcao auxiliar
	// converte ENUM em um par [data inicio, data fim]
	private LocalDate[] calcularIntervaloPeriodo(PeriodoAnalise periodo, LocalDate hoje) {
		if (periodo == null || periodo == PeriodoAnalise.HOJE) {
			return new LocalDate[]{hoje, hoje};
		}

		switch (periodo) {
			case ESTA_SEMANA:

				int diasDesdeDomingo = hoje.getDayOfWeek().getValue() % 7;
				LocalDate domingo = hoje.minusDays(diasDesdeDomingo);
				LocalDate sabado = domingo.plusDays(6);
				return new LocalDate[]{domingo, sabado};

			case ESTE_MES:
				LocalDate primeiroDiaMes = hoje.withDayOfMonth(1);
				LocalDate ultimoDiaMes = hoje.withDayOfMonth(hoje.lengthOfMonth());
				return new LocalDate[]{primeiroDiaMes, ultimoDiaMes};

			case ESTE_SEMESTRE:
				int ano = hoje.getYear();
				if (hoje.getMonthValue() <= 6) {
					return new LocalDate[]{LocalDate.of(ano, 1, 1), LocalDate.of(ano, 6, 30)};
				} else {
					return new LocalDate[]{LocalDate.of(ano, 7, 1), LocalDate.of(ano, 12, 31)};
				}

			default:
				return new LocalDate[]{hoje, hoje};
		}
	}

}
