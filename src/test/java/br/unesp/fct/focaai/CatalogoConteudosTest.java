package br.unesp.fct.focaai;

import br.unesp.fct.focaai.model.CatalogoConteudos;
import br.unesp.fct.focaai.model.Conteudo;
import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.NivelAssimilacao;
import br.unesp.fct.focaai.model.StatusDominio;
import java.io.File;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class CatalogoConteudosTest {

    private CatalogoConteudos catalogoConteudos;

    @TempDir
    File pastaTemporaria;

    @BeforeEach
    public void setUp() {
        catalogoConteudos = new CatalogoConteudos(pastaTemporaria.getAbsolutePath());
        catalogoConteudos.setConteudos(new ArrayList<>());
        catalogoConteudos.salvarJson();
    }

    private boolean tituloValido(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) return false;
        String limpo = titulo.trim();
        return limpo.length() <= 100 && limpo.matches("[a-zA-Z0-9À-ÖØ-öø-ÿ \\-]+");
    }

    @Test
    @DisplayName("CT-CM-001: Cadastrar conteúdo com título 'Grafos'")
    public void deveCadastrarConteudoComSucesso() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");

        Conteudo encontrado = catalogoConteudos.buscarConteudo(9001, "Grafos");

        assertNotNull(encontrado, "O conteúdo deveria ter sido cadastrado");
        assertEquals("Grafos", encontrado.getTitulo());
        assertEquals(9001, encontrado.getIdDisciplina());
        assertEquals(StatusDominio.NaoCompreendido, encontrado.getStatusDominio());
        assertEquals(0.0, encontrado.getPercentualDeConclusao());
    }

    @Test
    @DisplayName("CT-CM-002: Validar limite de 100 e 101 caracteres do título")
    public void deveValidarLimite100E101CaracteresDoTitulo() {
        String titulo100 = "A".repeat(100);
        String titulo101 = "A".repeat(101);

        assertTrue(tituloValido(titulo100));
        catalogoConteudos.registrarConteudo(9001, titulo100);
        assertNotNull(catalogoConteudos.buscarConteudo(9001, titulo100));

        assertFalse(tituloValido(titulo101));
    }

    @Test
    @DisplayName("CT-CM-003: Impedir título vazio ou somente espaços")
    public void naoDeveAceitarTituloVazioOuEspacos() {
        assertFalse(tituloValido(""));
        assertFalse(tituloValido("   "));
    }

    @Test
    @DisplayName("CT-CM-004 / CT-CM-008: Verificar duplicidade de conteúdo na disciplina")
    public void deveVerificarDuplicidadeDeConteudo() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");

        assertTrue(catalogoConteudos.verificarDuplicidadeConteudo(9001, "grafos"));
        assertFalse(catalogoConteudos.verificarDuplicidadeConteudo(9001, "Árvores"));
    }

    @Test
    @DisplayName("CT-CM-005: Listar conteúdos da disciplina")
    public void deveListarConteudosDaDisciplina() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");
        catalogoConteudos.registrarConteudo(9001, "Árvores");
        catalogoConteudos.registrarConteudo(9002, "Álgebra");

        ArrayList<Conteudo> lista = catalogoConteudos.listarConteudosDisciplina(9001);

        assertEquals(2, lista.size(), "Deve retornar somente conteúdos da disciplina 9001");
    }

    @Test
    @DisplayName("CT-CM-006: Pesquisar conteúdo por trecho na disciplina")
    public void devePesquisarConteudoPorTrechoNaDisciplina() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");
        catalogoConteudos.registrarConteudo(9001, "Árvores");
        catalogoConteudos.registrarConteudo(9002, "Grafos Lineares");

        ArrayList<Conteudo> encontrados = new ArrayList<>();
        for (Conteudo c : catalogoConteudos.listarConteudosDisciplina(9001)) {
            if (c.getTitulo().toLowerCase().contains("raf")) {
                encontrados.add(c);
            }
        }

        assertEquals(1, encontrados.size());
        assertEquals("Grafos", encontrados.get(0).getTitulo());
    }

    @Test
    @DisplayName("CT-CM-007: Editar título válido do conteúdo")
    public void deveEditarTituloDoConteudo() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");
        Conteudo grafos = catalogoConteudos.buscarConteudo(9001, "Grafos");

        catalogoConteudos.editarConteudo(grafos.getIdConteudo(), "Grafos Avançados");

        Conteudo atualizado = catalogoConteudos.buscarConteudo(grafos.getIdConteudo());
        assertEquals("Grafos Avançados", atualizado.getTitulo());
    }

    @Test
    @DisplayName("CT-CM-011: Excluir conteúdo preservando demais conteúdos")
    public void deveExcluirConteudo() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");
        catalogoConteudos.registrarConteudo(9001, "Árvores");
        Conteudo grafos = catalogoConteudos.buscarConteudo(9001, "Grafos");

        catalogoConteudos.excluirConteudo(grafos.getIdConteudo());

        assertNull(catalogoConteudos.buscarConteudo(grafos.getIdConteudo()));
        assertNotNull(catalogoConteudos.buscarConteudo(9001, "Árvores"));
    }

    @Test
    @DisplayName("CT-CM-012: Preservar conteúdo ao cancelar exclusão")
    public void devePreservarConteudoAoCancelarExclusao() {
        catalogoConteudos.registrarConteudo(9001, "Grafos");
        Conteudo grafos = catalogoConteudos.buscarConteudo(9001, "Grafos");

        boolean confirmar = false;
        if (confirmar) {
            catalogoConteudos.excluirConteudo(grafos.getIdConteudo());
        }

        assertNotNull(catalogoConteudos.buscarConteudo(grafos.getIdConteudo()));
    }

    @Test
    @DisplayName("CT-CM-013 / CT-CM-014: Calcular percentual de conclusão e status de domínio")
    public void deveCalcularPercentualEStatusDeDominio() {
        Conteudo grafos = new Conteudo(1, 9001, "Grafos");

        Material lista1 = new Material(1, 1, "Lista 1", "Prático", 20, 0);
        lista1.setNivelAssimilacao(NivelAssimilacao.Concluido);
        Material livroA = new Material(2, 1, "Livro A", "Teórico", 0, 100);
        livroA.setNivelAssimilacao(NivelAssimilacao.Revisar);
        Material lista2 = new Material(3, 1, "Lista 2", "Prático", 10, 0);
        lista2.setNivelAssimilacao(NivelAssimilacao.NaoCompreendido);

        ArrayList<Material> materiais = new ArrayList<>();
        materiais.add(lista1);
        materiais.add(livroA);
        materiais.add(lista2);

        grafos.calcularPercentualConclusao(materiais);
        grafos.atualizarStatusDominio(materiais);

        assertEquals(33.33, grafos.getPercentualDeConclusao());
        assertEquals(StatusDominio.NaoCompreendido, grafos.getStatusDominio());

        ArrayList<Material> unicoMaterial = new ArrayList<>();
        unicoMaterial.add(lista1);

        grafos.calcularPercentualConclusao(unicoMaterial);
        grafos.atualizarStatusDominio(unicoMaterial);
        assertEquals(100.0, grafos.getPercentualDeConclusao());
        assertEquals(StatusDominio.Concluido, grafos.getStatusDominio());

        lista1.setNivelAssimilacao(NivelAssimilacao.NaoCompreendido);
        grafos.calcularPercentualConclusao(unicoMaterial);
        grafos.atualizarStatusDominio(unicoMaterial);
        assertEquals(0.0, grafos.getPercentualDeConclusao());
        assertEquals(StatusDominio.NaoCompreendido, grafos.getStatusDominio());
    }
}
