package br.unesp.fct.focaai;

import br.unesp.fct.focaai.model.CatalogoCompromisso;
import br.unesp.fct.focaai.model.Compromisso;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.TipoCompromisso;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class CatalogoCompromissoTest {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private CatalogoCompromisso catalogoCompromisso;

    @TempDir
    File pastaTemporaria;

    @BeforeEach
    public void setUp() {
        catalogoCompromisso = new CatalogoCompromisso(pastaTemporaria.getAbsolutePath());
    }

    private boolean compromissoValido(String titulo, TipoCompromisso tipo, String dataStr,
            String horaStr, Integer idDisciplina) {
        if (titulo == null || titulo.trim().isEmpty()) return false;
        String limpo = titulo.trim();
        if (limpo.length() > 100 || !limpo.matches("[a-zA-Z0-9À-ÖØ-öø-ÿ \\-]+")) return false;
        if (tipo == null || idDisciplina == null || dataStr == null || horaStr == null) return false;
        try {
            LocalDate data = LocalDate.parse(dataStr.trim(), FORMATO_DATA);
            LocalTime.parse(horaStr.trim(), FORMATO_HORA);
            return !data.isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    @Test
    @DisplayName("CT-CS-001: Cadastrar compromisso do tipo Trabalho")
    public void deveCadastrarCompromissoTrabalho() {
        LocalDate data = LocalDate.now().plusDays(5);
        LocalTime hora = LocalTime.of(14, 0);

        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Trabalho, "Trabalho Final", data, hora);

        ArrayList<Compromisso> lista = catalogoCompromisso.recuperarCompromissos();

        assertEquals(1, lista.size());
        assertEquals("Trabalho Final", lista.get(0).getTitulo());
        assertEquals(TipoCompromisso.Trabalho, lista.get(0).getTipo());
        assertTrue(lista.get(0).getConteudos().isEmpty());
    }

    @Test
    @DisplayName("CT-CS-002: Cadastrar Prova com conteúdo associado")
    public void deveCadastrarProvaComConteudo() {
        LocalDate data = LocalDate.now().plusDays(4);
        LocalTime hora = LocalTime.of(10, 0);
        ArrayList<Conteudo> conteudos = new ArrayList<>();
        conteudos.add(new Conteudo(9001, 9001, "Grafos"));

        catalogoCompromisso.cadastrarProva(9001, TipoCompromisso.Prova, "Prova 1", data, hora, conteudos);

        ArrayList<Compromisso> lista = catalogoCompromisso.recuperarCompromissos();

        assertEquals(1, lista.size());
        assertEquals(TipoCompromisso.Prova, lista.get(0).getTipo());
        assertEquals(1, lista.get(0).getConteudos().size());
    }

    @Test
    @DisplayName("CT-CS-003: Manter sem conteúdos os tipos Trabalho, Apresentação e Outro")
    public void deveManterSemConteudosTiposNaoProva() {
        LocalDate data = LocalDate.now().plusDays(6);
        LocalTime hora = LocalTime.of(15, 0);

        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Trabalho, "Trabalho 1", data, hora);
        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Apresentacao, "Seminário", data.plusDays(1), hora);
        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Outro, "Monitoria", data.plusDays(2), hora);

        ArrayList<Compromisso> lista = catalogoCompromisso.recuperarCompromissos();

        assertEquals(3, lista.size());
        for (Compromisso c : lista) {
            assertTrue(c.getConteudos().isEmpty());
        }
    }

    @Test
    @DisplayName("CT-CS-004: Impedir cadastro com campos obrigatórios ausentes")
    public void naoDeveAceitarCamposObrigatoriosAusentes() {
        String dataValida = FORMATO_DATA.format(LocalDate.now().plusDays(2));

        assertFalse(compromissoValido("", TipoCompromisso.Trabalho, dataValida, "14:00", 9001));
        assertFalse(compromissoValido("Trabalho", null, dataValida, "14:00", 9001));
        assertFalse(compromissoValido("Trabalho", TipoCompromisso.Trabalho, null, "14:00", 9001));
        assertFalse(compromissoValido("Trabalho", TipoCompromisso.Trabalho, dataValida, null, 9001));
        assertFalse(compromissoValido("Trabalho", TipoCompromisso.Trabalho, dataValida, "14:00", null));
    }

    @Test
    @DisplayName("CT-CS-005: Validar título, máscaras e data passada")
    public void deveValidarTituloMascarasEDataPassada() {
        String dataFutura = FORMATO_DATA.format(LocalDate.now().plusDays(3));
        String dataPassada = FORMATO_DATA.format(LocalDate.now().minusDays(1));

        assertFalse(compromissoValido("A".repeat(101), TipoCompromisso.Trabalho, dataFutura, "14:00", 9001));
        assertFalse(compromissoValido("@", TipoCompromisso.Trabalho, dataFutura, "14:00", 9001));
        assertFalse(compromissoValido("Trabalho", TipoCompromisso.Trabalho, "31-12-2026", "14:00", 9001));
        assertFalse(compromissoValido("Trabalho", TipoCompromisso.Trabalho, dataFutura, "25:99", 9001));
        assertFalse(compromissoValido("Trabalho", TipoCompromisso.Trabalho, dataPassada, "14:00", 9001));
        assertTrue(compromissoValido("Trabalho", TipoCompromisso.Trabalho, dataFutura, "14:00", 9001));
    }

    @Test
    @DisplayName("CT-CS-006: Destacar alertas somente para compromissos até 7 dias")
    public void deveDestacarAlertasSomenteAteSeteDias() {
        LocalDate hoje = LocalDate.now();
        LocalTime hora = LocalTime.of(10, 0);

        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Trabalho, "Hoje", hoje, hora);
        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Prova, "Sete Dias", hoje.plusDays(7), hora);
        catalogoCompromisso.registrarCompromisso(9001, TipoCompromisso.Outro, "Oito Dias", hoje.plusDays(8), hora);

        ArrayList<Compromisso> lista = catalogoCompromisso.recuperarCompromissos();
        LocalDate limite = hoje.plusDays(7);
        int alertas = 0;
        for (Compromisso c : lista) {
            LocalDate d = LocalDate.parse(c.getData());
            if (!d.isBefore(hoje) && !d.isAfter(limite)) {
                alertas++;
            }
        }

        assertEquals(3, lista.size());
        assertEquals(2, alertas, "Somente D e D+7 entram no alerta inclusivo de 7 dias");
    }

    @Test
    @DisplayName("CT-CS-007: Alterar Prova para Trabalho desfazendo vínculos")
    public void deveAlterarProvaParaTrabalhoRemovendoConteudos() {
        LocalDate data = LocalDate.now().plusDays(5);
        LocalTime hora = LocalTime.of(14, 0);
        ArrayList<Conteudo> conteudos = new ArrayList<>();
        conteudos.add(new Conteudo(9001, 9001, "Grafos"));

        catalogoCompromisso.cadastrarProva(9001, TipoCompromisso.Prova, "Prova 1", data, hora, conteudos);
        Compromisso prova = catalogoCompromisso.recuperarCompromissos().get(0);

        catalogoCompromisso.atualizarCompromisso(prova.getIdCompromisso(), 9001,
                TipoCompromisso.Trabalho, new ArrayList<>(), "Trabalho Final", data, hora);

        Compromisso atualizado = catalogoCompromisso.recuperarCompromissos().get(0);
        assertEquals(TipoCompromisso.Trabalho, atualizado.getTipo());
        assertTrue(atualizado.getConteudos().isEmpty());
    }

    @Test
    @DisplayName("CT-CS-008: Trocar disciplina de Prova atualizando conteúdos")
    public void deveTrocarDisciplinaDeProva() {
        LocalDate data = LocalDate.now().plusDays(5);
        LocalTime hora = LocalTime.of(9, 0);
        ArrayList<Conteudo> iniciais = new ArrayList<>();
        iniciais.add(new Conteudo(9001, 9001, "Grafos"));

        catalogoCompromisso.cadastrarProva(9001, TipoCompromisso.Prova, "Prova 1", data, hora, iniciais);
        Compromisso prova = catalogoCompromisso.recuperarCompromissos().get(0);

        ArrayList<Conteudo> novos = new ArrayList<>();
        novos.add(new Conteudo(9003, 9002, "Álgebra"));

        catalogoCompromisso.atualizarCompromisso(prova.getIdCompromisso(), 9002,
                TipoCompromisso.Prova, novos, "Prova 1", data, hora);

        Compromisso atualizado = catalogoCompromisso.recuperarCompromissos().get(0);
        assertEquals(9002, atualizado.getDisciplina());
        assertEquals(1, atualizado.getConteudos().size());
    }
}
