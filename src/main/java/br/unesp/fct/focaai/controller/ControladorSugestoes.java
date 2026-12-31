package br.unesp.fct.focaai.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.PriorityQueue;

import br.unesp.fct.focaai.model.*;


public class ControladorSugestoes {

	private CatalogoConteudos catalogoConteudos;

	private CatalogoCompromisso catalogoCompromisso;

	private ArrayList<SugestaoEstudo> sugestaoEstudo;

	public ArrayList<SugestaoEstudo> gerarSugestoesEstudo() {
		catalogoConteudos = new CatalogoConteudos();
		ArrayList<Conteudo> conts = catalogoConteudos.listarConteudos();

		if (conts == null || conts.isEmpty()) {
        	return new ArrayList<>();
    	}

		catalogoCompromisso = new CatalogoCompromisso();
		ArrayList<Compromisso> comprs = catalogoCompromisso.recuperarCompromissos();


		ArrayList<Compromisso> provasMaisProximas = provasMaisProximas(conts, comprs);

		CatalogoSugestaoEstudo catalogoSugestao = new CatalogoSugestaoEstudo();

		for (int i = 0; i < conts.size(); i++) {
			Conteudo conteudo = conts.get(i);
			Compromisso prova = provasMaisProximas.get(i);

			// marca true se tem prova para o conteúdo i
			boolean temProvaFutura = (prova != null);

			// se tem prova futura, pega a data (de String para LocalDate)
			LocalDate dataProvaMaisProxima = temProvaFutura ? LocalDate.parse(prova.getData()) : null;

			// Executado antes de calcularIndicePrioridadeAHP (invertido na numeração 3.3/3.4 do diagrama),
			// pois o cálculo do índice depende de dataProvaMaisProxima.

			// calcula o índice (nota de prioridade)
			double indice = calcularIndicePrioridadeAHP(conteudo, dataProvaMaisProxima);

			// cria a sugestão
			catalogoSugestao.criarSugestao(conteudo, indice, temProvaFutura, dataProvaMaisProxima);
    	}


		// interface
		ArrayList<SugestaoEstudo> sugestoes = catalogoSugestao.apresentarSugestoes();

		this.sugestaoEstudo = ordenarSugestoesPorPrioridade(sugestoes);

    	return this.sugestaoEstudo;
}

	public double calcularIndicePrioridadeAHP(Conteudo conteudo, LocalDate dataProvaMaisProxima) {

		// proximidade da prova (dias restantes)
		double pontuacaoProximidade = 0.0;

		if (dataProvaMaisProxima != null) {
			long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), dataProvaMaisProxima);
			pontuacaoProximidade = Math.max(0.0, 100.0 - ((diasRestantes / 30.0) * 100.0));
		}

		// dominio do conteúdo
		double pontuacaoDominio = 100.0; // NaoCompreendido

		if (conteudo.getStatusDominio() == StatusDominio.Revisar) {
			pontuacaoDominio = 50.0;
		} else if (conteudo.getStatusDominio() == StatusDominio.Concluido) {
			pontuacaoDominio = 0.0;
		}

		// percentual de conclusão pendente
		double percentual = (conteudo.getPercentualDeConclusao() != null) ? conteudo.getPercentualDeConclusao() : 0.0;
		double pontuacaoConclusaoPendente = 100.0 - percentual;

		// calculando resultado final
		double somaPonderada = (0.619 * pontuacaoProximidade) + (0.284 * pontuacaoDominio) + (0.096 * pontuacaoConclusaoPendente);

		// Arredondamento matemático padrão para 2 casas decimais somente no resultado final
		return BigDecimal.valueOf(somaPonderada).setScale(2, RoundingMode.HALF_UP).doubleValue();
	}

	public ArrayList<SugestaoEstudo> ordenarSugestoesPorPrioridade(ArrayList<SugestaoEstudo> sugestoes) {
		PriorityQueue<SugestaoEstudo> minHeap = new PriorityQueue<>((a, b) -> {
			// 1. Maior índice de prioridade tem maior urgência (sai primeiro da heap)
			int cmpIndice = Double.compare(b.getIndicePrioridade(), a.getIndicePrioridade());
			if (cmpIndice != 0) return cmpIndice;

			// 2. Desempate 1: quem tem prova futura sai primeiro
			int cmpTemProva = Boolean.compare(b.isTemProvaFutura(), a.isTemProvaFutura());
			if (cmpTemProva != 0) return cmpTemProva;

			// 3. Desempate 2: data da prova mais próxima sai primeiro
			if (a.isTemProvaFutura() && b.isTemProvaFutura()) {
				int cmpData = a.getDataProvaMaisProxima().compareTo(b.getDataProvaMaisProxima());
				if (cmpData != 0) return cmpData;
			}

			// 4. Desempate 3: ordem alfabética do título
			String tituloA = (a.getConteudo() != null && a.getConteudo().getTitulo() != null)
					? a.getConteudo().getTitulo() : "";
			String tituloB = (b.getConteudo() != null && b.getConteudo().getTitulo() != null)
					? b.getConteudo().getTitulo() : "";
			return tituloA.compareToIgnoreCase(tituloB);
		});

		minHeap.addAll(sugestoes);

		ArrayList<SugestaoEstudo> ordenadas = new ArrayList<>();
		while (!minHeap.isEmpty()) {
			ordenadas.add(minHeap.poll());
		}
		return ordenadas;
	}

	public ArrayList<Compromisso> provasMaisProximas(ArrayList<Conteudo> conteudos, ArrayList<Compromisso> compromissos) {
		ArrayList<Compromisso> resultado = new ArrayList<>();
		LocalDate hoje = LocalDate.now();

		if (conteudos == null) {
			return resultado;
		}

		for (Conteudo conteudo : conteudos) {
			Compromisso provaMaisProxima = null;
			LocalDate menorData = null;

			if (compromissos != null) {
				for (Compromisso comp : compromissos) {
					// Só considera compromissos do tipo prova
					if (comp == null || comp.getTipo() != TipoCompromisso.Prova || comp.getData() == null) {
						continue;
					}

					// verifica se a data é futura ou igual a data atual
					LocalDate dataProva = LocalDate.parse(comp.getData());
					if (dataProva.isBefore(hoje)) {
						continue;
					}

					// verifica se este conteúdo está associado a prova
					boolean pertenceAoConteudo = false;
					if (comp.getConteudos() != null) {
						for (Object obj : comp.getConteudos()) {
							if (obj instanceof Conteudo c && c.getIdConteudo() == conteudo.getIdConteudo()) {
								pertenceAoConteudo = true;
								break;
							}
						}
					}

					if (!pertenceAoConteudo) {
						continue;
					}

					// mantem a prova futura com a menor data (mais próxima)
					if (menorData == null || dataProva.isBefore(menorData)) {
						menorData = dataProva;
						provaMaisProxima = comp;
					}
				}
			}
			// mantem o mesmo indice de 'conteudos' (null se não houver prova futura)
			resultado.add(provaMaisProxima);
		}
		return resultado;
	}

}
