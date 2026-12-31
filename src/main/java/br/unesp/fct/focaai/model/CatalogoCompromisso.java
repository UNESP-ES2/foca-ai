package br.unesp.fct.focaai.model;

import br.unesp.fct.focaai.Json.ControladorContagem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class CatalogoCompromisso {

	private ArrayList<Compromisso> compromissos = new ArrayList<>();

	private final File arquivoJson;
	private final ObjectMapper objectMapper;

	public CatalogoCompromisso() {
		this("src/main/java/br/unesp/fct/focaai/Json");
	}

	public CatalogoCompromisso(String caminhoPacote) {
		File pastaDiretorio = new File(caminhoPacote);
		arquivoJson = new File(pastaDiretorio, "compromissos.json");

		this.objectMapper = new ObjectMapper();
		this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

		carregarJson();
	}

	public void registrarCompromisso(int idDisciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario) {
		carregarJson();

		ControladorContagem controladorContagem = new ControladorContagem();

		int id = controladorContagem.encontrarId("Compromisso");

		Compromisso d = new Compromisso(id, titulo, tipo, data, horario, idDisciplina, new ArrayList<Conteudo>());

		compromissos.add(d);

		salvarJson();
	}

	public void cadastrarProva(int idDisciplina, TipoCompromisso tipo, String titulo, LocalDate data, LocalTime horario, ArrayList<Conteudo> conteudos) {
		carregarJson();

		ControladorContagem controladorContagem = new ControladorContagem();

		int id = controladorContagem.encontrarId("Compromisso");

		Compromisso d = new Compromisso(id, titulo, tipo, data, horario, idDisciplina, conteudos);

		compromissos.add(d);

		salvarJson();

	}

	public ArrayList<Compromisso> recuperarCompromissos() {
		carregarJson();

		return compromissos;
	}

	public void atualizarCompromisso(int idCompromisso, int idDisciplina, TipoCompromisso tipo, ArrayList<Conteudo> conteudos, String titulo, LocalDate data, LocalTime horario) {
		carregarJson();

		for (Compromisso c : compromissos){
			if (c.getIdCompromisso() == idCompromisso){
				c.atualizarDados(idDisciplina, tipo, conteudos, titulo, data, horario);
			}
		}


		salvarJson();
	}

	public void excluirCompromisso(int idCompromisso) {
		carregarJson();

		for (Compromisso c: compromissos){
			if (c.getIdCompromisso() == idCompromisso){
				compromissos.remove(c);
				break;
			}
		}
		salvarJson();
	}

	public void salvarJson() {

		// cria um arquivo temporário na mesma pasta do arquivo oficial
		File arquivoTemp = new File(arquivoJson.getParent(), arquivoJson.getName() + ".tmp");

		try {
			//  escreve primeiro no arquivo temporário
			objectMapper.writeValue(arquivoTemp, this.compromissos);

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
				this.compromissos = objectMapper.readValue(arquivoJson, new TypeReference<ArrayList<Compromisso>>() {});
			} catch (IOException e) {
				System.err.println("Erro ao carregar o arquivo JSON: " + e.getMessage());
				this.compromissos = new ArrayList<>();
			}
		}
	}

}
