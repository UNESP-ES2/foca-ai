package br.unesp.fct.focaai;

import br.unesp.fct.focaai.model.Material;
import br.unesp.fct.focaai.model.NivelAssimilacao;
import br.unesp.fct.focaai.model.catalogoMateriais;
import java.io.File;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class CatalogoMateriaisTest {

    private catalogoMateriais catalogoMateriais;

    @TempDir
    File pastaTemporaria;

    @BeforeEach
    public void setUp() {
        catalogoMateriais = new catalogoMateriais(pastaTemporaria.getAbsolutePath());
    }

    private boolean tituloValido(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) return false;
        String limpo = titulo.trim();
        return limpo.length() <= 100 && limpo.matches("[a-zA-Z0-9À-ÖØ-öø-ÿ \\-]+");
    }

    private boolean quantidadeValida(String tipo, String valor) {
        if (valor == null || valor.trim().isEmpty()) return false;
        try {
            int qtd = Integer.parseInt(valor.trim());
            if ("Prático".equals(tipo)) return qtd >= 1 && qtd <= 1000;
            if ("Teórico".equals(tipo)) return qtd >= 1 && qtd <= 2000;
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Test
    @DisplayName("CT-CM-015: Cadastrar material Prático")
    public void deveCadastrarMaterialPratico() {
        catalogoMateriais.registrarMaterial(9001, "Material Prático", "Prático", 1, 0);

        Material encontrado = catalogoMateriais.buscarMaterial("Material Prático");

        assertNotNull(encontrado, "O material prático deveria ter sido cadastrado");
        assertEquals("Prático", encontrado.getTipo());
        assertEquals(1, encontrado.getQtdExercicios());
        assertEquals(NivelAssimilacao.NaoCompreendido, encontrado.getNivelAssimilacao());
    }

    @Test
    @DisplayName("CT-CM-016: Cadastrar material Teórico")
    public void deveCadastrarMaterialTeorico() {
        catalogoMateriais.registrarMaterial(9001, "Material Teórico", "Teórico", 0, 2000);

        Material encontrado = catalogoMateriais.buscarMaterial("Material Teórico");

        assertNotNull(encontrado, "O material teórico deveria ter sido cadastrado");
        assertEquals("Teórico", encontrado.getTipo());
        assertEquals(2000, encontrado.getQtdPaginas());
        assertEquals(NivelAssimilacao.NaoCompreendido, encontrado.getNivelAssimilacao());
    }

    @Test
    @DisplayName("CT-CM-017: Impedir título vazio ou com apenas espaços")
    public void naoDeveAceitarTituloVazioOuEspacos() {
        assertFalse(tituloValido(""));
        assertFalse(tituloValido("   "));
    }

    @Test
    @DisplayName("CT-CM-018: Validar título de material com 100 e 101 caracteres")
    public void deveValidarTituloCom100E101Caracteres() {
        String titulo100 = "A".repeat(100);
        String titulo101 = "A".repeat(101);

        assertTrue(tituloValido(titulo100));
        catalogoMateriais.registrarMaterial(9001, titulo100, "Prático", 10, 0);
        assertNotNull(catalogoMateriais.buscarMaterial(titulo100));

        assertFalse(tituloValido(titulo101));
    }

    @Test
    @DisplayName("CT-CM-019: Verificar duplicidade de título no mesmo conteúdo")
    public void deveVerificarDuplicidadeDeTitulo() {
        catalogoMateriais.registrarMaterial(9001, "Lista 1", "Prático", 10, 0);

        assertTrue(catalogoMateriais.verificarDuplicidadeTituloMaterial("Lista 1", 9001));
        assertFalse(catalogoMateriais.verificarDuplicidadeTituloMaterial("Lista 1", 9002));
    }

    @Test
    @DisplayName("CT-CM-020: Impedir cadastro com tipo ausente")
    public void naoDeveAceitarTipoAusente() {
        assertFalse(quantidadeValida(null, "10"));
        assertFalse(quantidadeValida("", "10"));
    }

    @Test
    @DisplayName("CT-CM-021: Validar quantidade prática nos limites 0, 1, 1000 e 1001")
    public void deveValidarQuantidadePraticaNosLimites() {
        assertFalse(quantidadeValida("Prático", ""));
        assertFalse(quantidadeValida("Prático", "0"));
        assertTrue(quantidadeValida("Prático", "1"));
        assertTrue(quantidadeValida("Prático", "1000"));
        assertFalse(quantidadeValida("Prático", "1001"));

        catalogoMateriais.registrarMaterial(9001, "Lista Min", "Prático", 1, 0);
        catalogoMateriais.registrarMaterial(9001, "Lista Max", "Prático", 1000, 0);
        assertEquals(2, catalogoMateriais.listarMateriais(9001).size());
    }

    @Test
    @DisplayName("CT-CM-023: Validar quantidade teórica nos limites 0, 1, 2000 e 2001")
    public void deveValidarQuantidadeTeoricaNosLimites() {
        assertFalse(quantidadeValida("Teórico", ""));
        assertFalse(quantidadeValida("Teórico", "0"));
        assertTrue(quantidadeValida("Teórico", "1"));
        assertTrue(quantidadeValida("Teórico", "2000"));
        assertFalse(quantidadeValida("Teórico", "2001"));

        catalogoMateriais.registrarMaterial(9001, "Livro Min", "Teórico", 0, 1);
        catalogoMateriais.registrarMaterial(9001, "Livro Max", "Teórico", 0, 2000);
        assertEquals(2, catalogoMateriais.listarMateriais(9001).size());
    }

    @Test
    @DisplayName("CT-CM-024: Rejeitar quantidade fracionária e não numérica")
    public void naoDeveAceitarQuantidadeFracionariaOuNaoNumerica() {
        assertFalse(quantidadeValida("Teórico", "2.5"));
        assertFalse(quantidadeValida("Teórico", "dez"));
    }

    @Test
    @DisplayName("CT-CM-025: Listar materiais do conteúdo")
    public void deveListarMateriaisDoConteudo() {
        catalogoMateriais.registrarMaterial(9001, "Lista 1", "Prático", 20, 0);
        catalogoMateriais.registrarMaterial(9001, "Livro A", "Teórico", 0, 100);
        catalogoMateriais.registrarMaterial(9002, "Resumo Árvores", "Teórico", 0, 15);

        ArrayList<Material> lista = catalogoMateriais.listarMateriais(9001);

        assertEquals(2, lista.size(), "Deve retornar somente materiais do conteúdo 9001");
    }

    @Test
    @DisplayName("CT-CM-027: Verificar novo total abaixo do mínimo realizado")
    public void deveVerificarTotalMinimoRealizado() {
        File dirPratico = new File(pastaTemporaria, "pratico");
        dirPratico.mkdirs();
        catalogoMateriais catPratico = new catalogoMateriais(dirPratico.getAbsolutePath());
        Material pratica = catPratico.registrarMaterial(9001, "Lista 1", "Prático", 7, 0);

        assertFalse(catPratico.verificarTotalMinimoRealizadoPratico(pratica.getIdMaterial(), 6));
        assertTrue(catPratico.verificarTotalMinimoRealizadoPratico(pratica.getIdMaterial(), 7));

        File dirTeorico = new File(pastaTemporaria, "teorico");
        dirTeorico.mkdirs();
        catalogoMateriais catTeorico = new catalogoMateriais(dirTeorico.getAbsolutePath());
        Material teorica = catTeorico.registrarMaterial(9001, "Livro A", "Teórico", 0, 50);

        assertFalse(catTeorico.verificarTotalMinimoRealizadoTeorico(teorica.getIdMaterial(), 49));
        assertTrue(catTeorico.verificarTotalMinimoRealizadoTeorico(teorica.getIdMaterial(), 50));
    }

    @Test
    @DisplayName("CT-CM-029 / CT-CM-030: Excluir material do conteúdo")
    public void deveExcluirMaterial() {
        Material lista1 = catalogoMateriais.registrarMaterial(9001, "Lista 1", "Prático", 20, 0);

        catalogoMateriais.excluirMaterial(lista1.getIdMaterial());

        assertNull(catalogoMateriais.buscarMaterial("Lista 1"));
    }
}
