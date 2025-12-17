/* ***************************************************************
* Autora............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 10/06/2025
* Ultima alteracao.: 18/06/2025
* Nome.............: Cliente.java
* Funcao...........: Thread que representa a jornada de uma cliente, desde
* a tentativa de entrar na fila ate ser chamada para o atendimento.
*************************************************************** */
package model;

import controller.ControllerTela2;

public class Cliente extends Thread {
    public static volatile boolean threadRun = true;
    private ControllerTela2 controller;

    /*
     * ***************************************************************
     * Metodo: Construtor Cliente
     * Funcao: Inicializa o objeto recebendo uma referencia ao controller
     * principal para poder se comunicar com ele.
     * Parametros: ControllerTela2 controller - a referencia ao controller.
     * Retorno: Nenhum
     */
    public Cliente(ControllerTela2 controller) {
        this.controller = controller;
    }

    /*
     * ***************************************************************
     * Metodo: run
     * Funcao: O ciclo de vida da thread. Representa a jornada da cliente.
     * Ela tenta entrar na fila. Se conseguir, incrementa o contador,
     * atualiza a fila visual, acorda a cabeleireira ('customers.release')
     * e depois espera a sua vez ('barbers.acquire'). Ao ser chamada,
     * ela sai da fila de espera e seu trabalho termina.
     * Parametros: Nao ha parametros.
     * Retorno: void
     */
    @Override
    public void run() {
        try {
            while (ControllerTela2.isPaused) {
                sleep(200);
            }

            ControllerTela2.mutex.acquire();
            if (ControllerTela2.waiting < ControllerTela2.CHAIRS) {
                ControllerTela2.waiting++;
                controller.atualizarFilaVisual();
                ControllerTela2.customers.release();
                ControllerTela2.mutex.release();

                ControllerTela2.barbers.acquire();

                // Quando eh chamada, a cliente eh removida da contagem da fila de espera.
                ControllerTela2.mutex.acquire();
                ControllerTela2.waiting--;
                controller.atualizarFilaVisual();
                ControllerTela2.mutex.release();

            } else {
                controller.mostrarSalaoCheio(true);
                ControllerTela2.mutex.release();
            }
        } catch (InterruptedException e) {
            threadRun = false;
        }
    }
}