package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FilaReservasTest {
    @Test
    void filaNovaEstaVazia() {
        FilaReservas fila = new FilaReservas();
        assertEquals(0, fila.tamanho());
        assertEquals(Optional.empty(), fila.proximo());
    }

    @Test
    void alunosRespeitamOrdemDeChegadaEProximoRemove() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        assertEquals(2, fila.tamanho());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(1, fila.tamanho());
        assertEquals(Optional.of("bia"), fila.proximo());
        assertEquals(Optional.empty(), fila.proximo());
    }

    @Test
    void professoresFicamAntesDosAlunosMantendoOrdemEntreSi() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("prof1", TipoUsuario.PROFESSOR);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("prof2", TipoUsuario.PROFESSOR);
        assertEquals(Optional.of("prof1"), fila.proximo());
        assertEquals(Optional.of("prof2"), fila.proximo());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("bia"), fila.proximo());
    }

    @Test
    void visitanteNaoPodeReservar() {
        FilaReservas fila = new FilaReservas();
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("visita", TipoUsuario.VISITANTE));
        assertEquals(0, fila.tamanho());
    }

    @Test
    void usuarioDuplicadoNaoPodeReservar() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("ana", TipoUsuario.ALUNO);
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("ana", TipoUsuario.PROFESSOR));
    }

    @Test
    void filaAceitaNoMaximoCincoReservas() {
        FilaReservas fila = new FilaReservas();
        for (int i = 1; i <= 5; i++) fila.reservar("u" + i, TipoUsuario.ALUNO);
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("u6", TipoUsuario.PROFESSOR));
        assertEquals(5, fila.tamanho());
    }

    @Test
    void cancelarRemoveEInformaSeEncontrou() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("ana", TipoUsuario.ALUNO);
        assertTrue(fila.cancelar("ana"));
        assertFalse(fila.cancelar("ana"));
        assertEquals(0, fila.tamanho());
    }

    @Test
    void posicaoComecaEmUmEZeroQuandoAusente() {
        FilaReservas fila = new FilaReservas();
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("prof", TipoUsuario.PROFESSOR);
        assertEquals(1, fila.posicao("prof"));
        assertEquals(2, fila.posicao("ana"));
        assertEquals(0, fila.posicao("x"));
    }

    @Test
    void entradasNulasOuEmBrancoSaoInvalidas() {
        FilaReservas fila = new FilaReservas();
        assertThrows(IllegalArgumentException.class, () -> fila.reservar(null, TipoUsuario.ALUNO));
        assertThrows(IllegalArgumentException.class, () -> fila.reservar("  ", TipoUsuario.ALUNO));
        assertThrows(IllegalArgumentException.class, () -> fila.reservar("ana", null));
        assertThrows(IllegalArgumentException.class, () -> fila.posicao(null));
        assertThrows(IllegalArgumentException.class, () -> fila.cancelar(" "));
    }
}