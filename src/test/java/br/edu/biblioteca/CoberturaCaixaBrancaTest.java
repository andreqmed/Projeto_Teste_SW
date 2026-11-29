package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CoberturaCaixaBrancaTest {
    private final RegrasBiblioteca regras = new RegrasBiblioteca();

    @Test
    void podeEmprestarQuandoMultaNoLimiteEHaAtrasoDeveNegar() {
        assertFalse(regras.podeEmprestar(TipoUsuario.ALUNO, 0, 1000, true));
    }

    @Test
    void multaTotalAcimaDoTetoDeveRetornarTetoDeCemReais() {
        assertEquals(10000, regras.multaTotalCentavos(
                TipoUsuario.ALUNO, new int[]{40, 40, 40}));
    }

    @Test
    void multaTotalDeListaVaziaDeveSerZero() {
        assertEquals(0, regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{}));
    }

    @Test
    void multaTotalDeUmEmprestimoDeveIncluirPrimeiroElemento() {
        assertEquals(4000, regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{40}));
    }
}