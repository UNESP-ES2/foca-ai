package br.unesp.fct.focaai;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import br.unesp.fct.focaai.controller.ControladorSessoesEstudo;
import br.unesp.fct.focaai.model.CatalogoSessoesEstudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.SessaoEstudo;

public class TestarSessao {

    public static void main(String[] args) throws InterruptedException {
        CatalogoSessoesEstudo catSessoes = new CatalogoSessoesEstudo();
        ControladorSessoesEstudo controlador = new ControladorSessoesEstudo();

        // 1. Cria uma sessão já encerrada ANTES de iniciar o verificador (testa RF6.1)
        SessaoEstudo sessao1 = catSessoes.registrarSessaoAgendada(
                1, 1, new ArrayList<Material>(),
                LocalDate.now().minusDays(1),
                LocalTime.of(10, 0),
                LocalTime.of(11, 0)
        );
        System.out.println("Sessao 1 antes de iniciar: " + sessao1.getEstado());

        // Inicia o verificador com intervalo de 2 segundos (em vez de 10 minutos)
        controlador.iniciarVerificacaoPeriodicaSessoes(2, TimeUnit.SECONDS);

        // Espera 1 segundo para a execução imediata (delay 0 -> RF6.1)
        Thread.sleep(1000);
        System.out.println("Sessao 1 apos iniciar (esperado Pendente): "
                + catSessoes.buscarSessao(sessao1.getIdSessao()).getEstado());

        // 2. Cria uma segunda sessão encerrada COM o verificador já rodando (testa RF6.1.1)
        SessaoEstudo sessao2 = catSessoes.registrarSessaoAgendada(
                1, 1, new ArrayList<Material>(),
                LocalDate.now().minusDays(1),
                LocalTime.of(12, 0),
                LocalTime.of(13, 0)
        );
        System.out.println("Sessao 2 recem-criada (esperado Agendada): " + sessao2.getEstado());

        // Espera 3 segundos para a próxima rodada automática do timer (RF6.1.1)
        Thread.sleep(3000);
        System.out.println("Sessao 2 apos 3s do timer (esperado Pendente): "
                + catSessoes.buscarSessao(sessao2.getIdSessao()).getEstado());

        // 3. Encerra o verificador
        controlador.pararVerificacaoPeriodicaSessoes();
        System.out.println("Verificador encerrado!");
    }
}
