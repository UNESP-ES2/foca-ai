package br.unesp.fct.focaai.model;


import java.time.LocalDate;
import java.util.ArrayList;

public class ProgramacaoCalendario {

	private LocalDate periodoReferencia;
	private ArrayList<Compromisso> compromissos;
    private ArrayList<SessaoEstudo> sessoes;
    private ArrayList<Compromisso> compromissosEmAlerta;

	public ProgramacaoCalendario(LocalDate periodoReferencia,
                                 ArrayList<Compromisso> compromissos,
                                 ArrayList<SessaoEstudo> sessoes,
                                 ArrayList<Compromisso> compromissosEmAlerta) {
        this.periodoReferencia = periodoReferencia;
        this.compromissos = (compromissos != null) ? compromissos : new ArrayList<>();
        this.sessoes = (sessoes != null) ? sessoes : new ArrayList<>();
        this.compromissosEmAlerta = (compromissosEmAlerta != null) ? compromissosEmAlerta : new ArrayList<>();
    }

	public LocalDate getPeriodoReferencia() {
        return periodoReferencia;
    }

    public ArrayList<Compromisso> getCompromissos() {
        return compromissos;
    }

    public ArrayList<SessaoEstudo> getSessoes() {
        return sessoes;
    }

    public ArrayList<Compromisso> getCompromissosEmAlerta() {
        return compromissosEmAlerta;
    }

}
