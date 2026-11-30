package br.unesp.fct.focaai;

import br.unesp.fct.focaai.model.CatalogoSessoesEstudo;
import br.unesp.fct.focaai.model.EstadoSessaoEstudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.SessaoEstudo;
import br.unesp.fct.focaai.model.catalogoMateriais;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

public class CatalogoSessoesEstudoTest {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private CatalogoSessoesEstudo catalogoSessoes;
    private catalogoMateriais catalogoMateriais;

    @TempDir
    File pastaTemporaria;

    @BeforeEach
    public void setUp() {
        catalogoSessoes = new CatalogoSessoesEstudo(pastaTemporaria.getAbsolutePath());
        catalogoMateriais = new catalogoMateriais(pastaTemporaria.getAbsolutePath());
    }

    private boolean horarioSessaoValido(LocalDate data, String inicioStr, String fimStr, LocalDateTime agoraRef) {
        if (data == null || inicioStr == null || fimStr == null) return false;
        try {
            LocalTime inicio = LocalTime.parse(inicioStr.trim(), FORMATO_HORA);
            LocalTime fim = LocalTime.parse(fimStr.trim(), FORMATO_HORA);
            return fim.isAfter(inicio) && LocalDateTime.of(data, inicio).isAfter(agoraRef);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    @Test
    @DisplayName("CT-CS-011: Agendar sessão válida com materiais do mesmo conteúdo")
    public void deveAgendarSessaoComMateriais() {
        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));
        materiais.add(new Material(2, 9001, "Livro A", "Teórico", 0, 100));

        SessaoEstudo sessao = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, LocalDate.now().plusDays(3), LocalTime.of(15, 0), LocalTime.of(16, 0));

        SessaoEstudo encontrada = catalogoSessoes.buscarSessao(sessao.getIdSessao());

        assertNotNull(encontrada, "A sessão deveria ter sido agendada");
        assertEquals(9001, encontrada.getIdDisciplina());
        assertEquals(9001, encontrada.getIdConteudo());
        assertEquals(2, encontrada.getMateriais().size());
        assertEquals(EstadoSessaoEstudo.Agendada, encontrada.getEstado());
    }

    @Test
    @DisplayName("CT-CS-012: Bloquear sessão sem material ou com material de outro conteúdo")
    public void deveValidarMateriaisDoConteudo() {
        ArrayList<Material> vazio = new ArrayList<>();
        assertFalse(catalogoMateriais.validarMateriais(9001, vazio));

        ArrayList<Material> outroConteudo = new ArrayList<>();
        outroConteudo.add(new Material(3, 9002, "Lista Árvores", "Prático", 10, 0));
        assertFalse(catalogoMateriais.validarMateriais(9001, outroConteudo));

        ArrayList<Material> validos = new ArrayList<>();
        validos.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));
        assertTrue(catalogoMateriais.validarMateriais(9001, validos));
    }

    @Test
    @DisplayName("CT-CS-013: Impedir início igual ou anterior ao momento atual")
    public void naoDevePermitirInicioIgualOuAnteriorAoMomentoAtual() {
        LocalDate hoje = LocalDate.now();
        LocalDateTime referencia = LocalDateTime.of(hoje, LocalTime.of(14, 0));

        assertFalse(horarioSessaoValido(hoje, "14:00", "15:00", referencia));
        assertFalse(horarioSessaoValido(hoje, "13:59", "15:00", referencia));
        assertTrue(horarioSessaoValido(hoje, "14:01", "15:00", referencia));
    }

    @Test
    @DisplayName("CT-CS-014: Validar máscaras, duração mínima e término no mesmo dia")
    public void deveValidarMascarasDuracaoETerminoNoMesmoDia() {
        LocalDate dataFutura = LocalDate.now().plusDays(4);
        LocalDateTime agora = LocalDateTime.now();

        assertFalse(horarioSessaoValido(dataFutura, "14:xx", "15:00", agora));
        assertFalse(horarioSessaoValido(dataFutura, "16:00", "16:00", agora));
        assertFalse(horarioSessaoValido(dataFutura, "16:00", "15:59", agora));
        assertFalse(horarioSessaoValido(dataFutura, "23:59", "00:00", agora));
        assertTrue(horarioSessaoValido(dataFutura, "16:00", "16:01", agora));

        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));
        SessaoEstudo sessao = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, dataFutura, LocalTime.of(16, 0), LocalTime.of(16, 1));
        assertNotNull(catalogoSessoes.buscarSessao(sessao.getIdSessao()));
    }

    @Test
    @DisplayName("CT-CS-017: Consultar sessões agendadas em dias diferentes da semana")
    public void deveConsultarSessoesEmDiasDiferentesDaSemana() {
        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));

        LocalDate dia1 = LocalDate.now().plusDays(2);
        LocalDate dia2 = LocalDate.now().plusDays(4);

        SessaoEstudo s1 = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, dia1, LocalTime.of(9, 0), LocalTime.of(10, 0));
        SessaoEstudo s2 = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, dia2, LocalTime.of(14, 0), LocalTime.of(15, 0));

        assertEquals(dia1.toString(), catalogoSessoes.buscarSessao(s1.getIdSessao()).getData());
        assertEquals(dia2.toString(), catalogoSessoes.buscarSessao(s2.getIdSessao()).getData());
    }

    @Test
    @DisplayName("CT-CS-018: Editar sessão futura mudando disciplina, conteúdo e materiais")
    public void deveEditarSessaoAgendada() {
        ArrayList<Material> iniciais = new ArrayList<>();
        iniciais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));

        SessaoEstudo sessao = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, iniciais, LocalDate.now().plusDays(5), LocalTime.of(10, 0), LocalTime.of(11, 0));

        ArrayList<Material> novos = new ArrayList<>();
        novos.add(new Material(2, 9003, "Caderno A", "Teórico", 0, 30));

        catalogoSessoes.atualizarSessao(sessao.getIdSessao(), 9002, 9003, novos,
                LocalDate.now().plusDays(6), LocalTime.of(15, 0), LocalTime.of(16, 0));

        SessaoEstudo atualizada = catalogoSessoes.buscarSessao(sessao.getIdSessao());
        assertEquals(9002, atualizada.getIdDisciplina());
        assertEquals(9003, atualizada.getIdConteudo());
        assertEquals("Caderno A", atualizada.getMateriais().get(0).getTitulo());
    }

    @Test
    @DisplayName("CT-CS-019: Verificar status Agendada para permitir edição")
    public void deveVerificarStatusSessaoAgendada() {
        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));

        SessaoEstudo sessao = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, LocalDate.now().plusDays(5), LocalTime.of(8, 0), LocalTime.of(9, 0));

        assertNotNull(catalogoSessoes.verificarStatusSessaoAgendada(sessao.getIdSessao()));
        assertNull(catalogoSessoes.verificarStatusSessaoAgendada(99999));
    }

    @Test
    @DisplayName("CT-CS-020: Excluir sessão de estudo agendada")
    public void deveExcluirSessaoAgendada() {
        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));

        SessaoEstudo sessao = catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, LocalDate.now().plusDays(5), LocalTime.of(14, 0), LocalTime.of(15, 0));

        catalogoSessoes.excluirSessao(sessao.getIdSessao());

        assertNull(catalogoSessoes.buscarSessao(sessao.getIdSessao()));
    }

    @Test
    @DisplayName("CT-CS-021: Consultar sessões pendentes sem incluir sessões agendadas")
    public void deveConsultarSessoesPendentes() {
        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(new Material(1, 9001, "Lista 1", "Prático", 20, 0));

        catalogoSessoes.registrarSessaoAgendada(
                9001, 9001, materiais, LocalDate.now().plusDays(2), LocalTime.of(8, 0), LocalTime.of(9, 0));

        assertTrue(catalogoSessoes.consultarSessoesPendentes().isEmpty());
    }
}
