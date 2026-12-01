package br.edu.biblioteca;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fila de reservas com prioridade para professores e ordem de chegada
 * preservada dentro de cada categoria.
 */
public class FilaReservas {
    private static final int CAPACIDADE_MAXIMA = 5;
    private final List<Reserva> reservas = new ArrayList<>();

    public void reservar(String usuario, TipoUsuario tipo) {
        validarDados(usuario, tipo);
        if (tipo == TipoUsuario.VISITANTE) {
            throw new IllegalStateException("visitantes não podem reservar");
        }
        if (indiceDe(usuario) >= 0) {
            throw new IllegalStateException("usuário já está na fila");
        }
        if (reservas.size() >= CAPACIDADE_MAXIMA) {
            throw new IllegalStateException("fila de reservas cheia");
        }
        inserirPorPrioridade(new Reserva(usuario, tipo));
    }

    public int tamanho() {
        return reservas.size();
    }

    public int posicao(String usuario) {
        validarUsuario(usuario);
        int indice = indiceDe(usuario);
        return indice < 0 ? 0 : indice + 1;
    }

    public boolean cancelar(String usuario) {
        validarUsuario(usuario);
        int indice = indiceDe(usuario);
        if (indice < 0) {
            return false;
        }
        reservas.remove(indice);
        return true;
    }

    public Optional<String> proximo() {
        if (reservas.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(reservas.remove(0).usuario());
    }

    private void inserirPorPrioridade(Reserva nova) {
        if (nova.tipo() == TipoUsuario.ALUNO) {
            reservas.add(nova);
            return;
        }
        int primeiraPosicaoDeAluno = reservas.size();
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).tipo() == TipoUsuario.ALUNO) {
                primeiraPosicaoDeAluno = i;
                break;
            }
        }
        reservas.add(primeiraPosicaoDeAluno, nova);
    }

    private void validarDados(String usuario, TipoUsuario tipo) {
        validarUsuario(usuario);
        if (tipo == null) {
            throw new IllegalArgumentException("tipo de usuário obrigatório");
        }
    }

    private void validarUsuario(String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("usuário obrigatório");
        }
    }

    private int indiceDe(String usuario) {
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).usuario().equals(usuario)) {
                return i;
            }
        }
        return -1;
    }

    private record Reserva(String usuario, TipoUsuario tipo) { }
}