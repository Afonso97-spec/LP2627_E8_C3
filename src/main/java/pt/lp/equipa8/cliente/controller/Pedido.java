package pt.lp.equipa8.cliente.controller;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.control.Label;


final class Pedido {

    /**
     * Executa uma operação em segundo plano.
     *
     * @param painel
     * @param aviso
     * @param acao
     * @param sucesso
     */
    static <T> void executar(Node painel,Label aviso,Callable<T> acao,Consumer<T> sucesso) {

        painel.setDisable(true);

        aviso.setText("A comunicar com a API...");

        Task<T> tarefa = new Task<>() {

            @Override
            protected T call() throws Exception {

                return acao.call();

            }

        };

        tarefa.setOnSucceeded(e -> {

            painel.setDisable(false);

            aviso.setText("");

            sucesso.accept(tarefa.getValue());

        });

        tarefa.setOnFailed(e -> {

            painel.setDisable(false);

            aviso.setText(tarefa.getException().getMessage());

        });

        Thread.startVirtualThread(tarefa);

    }

    /**
     * Valida e converte um código para long.
     *
     * @param texto
     * @param campo
     * @return código válido
     */
    static long codigo(String texto, String campo) {

        try {

            long numero = Long.parseLong(texto.strip());

            if (numero > 0) {

                return numero;

            }

        } catch (NumberFormatException ignorada) {

        }

        throw new IllegalArgumentException(
                campo + " deve ser um número inteiro positivo."
        );

    }

}