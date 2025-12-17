/* ***************************************************************
* Autora............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 10/06/2025
* Ultima alteracao.: 18/06/2025
* Nome.............: Cabeleleira.java
* Funcao...........: Thread que representa a cabeleireira. Gerencia o 
* atendimento, o tempo de corte e o estado de 'dormindo' ou 'trabalhando'.
*************************************************************** */
package model;

import controller.ControllerTela2;

public class Cabeleleira extends Thread {
  public static volatile boolean threadRun = true;
  private ControllerTela2 controller;

  /*
   * ***************************************************************
   * Metodo: Construtor Cabeleleira
   * Funcao: Inicializa o objeto recebendo uma referencia ao controller
   * principal para poder se comunicar com ele.
   * Parametros: ControllerTela2 controller - a referencia ao controller.
   * Retorno: Nenhum
   */
  public Cabeleleira(ControllerTela2 controller) {
    this.controller = controller;
  }

  /*
   * ***************************************************************
   * Metodo: run
   * Funcao: O ciclo de vida da thread. Em loop, ela primeiro verifica se
   * a fila esta vazia para poder dormir. Depois, espera um cliente
   * sinalizar ('customers.acquire'). Ao ser acordada, chama o cliente,
   * realiza o corte e depois espera o sinal de que o atendimento foi
   * completamente finalizado antes de comecar um novo ciclo.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  @Override
  public void run() {
    while (threadRun) {
      try {
        if (ControllerTela2.waiting == 0) {
          controller.cabeleireiraDorme();
        }

        ControllerTela2.customers.acquire();

        while (ControllerTela2.isPaused) {
          sleep(200);
        }

        ControllerTela2.mutex.acquire();
        if (ControllerTela2.waiting == ControllerTela2.CHAIRS) {
          controller.mostrarSalaoCheio(false);
        }
        ControllerTela2.mutex.release();

        cutHair();

        ControllerTela2.corteFinalizado.acquire();

      } catch (InterruptedException e) {
        threadRun = false;
      }
    }
  }

  /*
   * ***************************************************************
   * Metodo: cutHair
   * Funcao: Simula todo o processo de atendimento. Sinaliza para o proximo
   * cliente da fila ('barbers.release'), anima a cliente sentando
   * na cadeira, e entao a thread da cabeleireira dorme ('sleep')
   * pelo tempo determinado pelo slider, simulando que ela esta
   * ocupada. Ao final, anima o fim do corte.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  private void cutHair() throws InterruptedException {
    ControllerTela2.barbers.release();

    controller.animarAtendimento();

    long tempoDeCorte = controller.getVelocidadeCorte();
    sleep(tempoDeCorte);

    controller.animarFimDeAtendimento();
  }
}