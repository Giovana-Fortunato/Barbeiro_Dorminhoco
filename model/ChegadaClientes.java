/* ***************************************************************
* Autora............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 10/06/2025
* Ultima alteracao.: 18/06/2025
* Nome.............: ChegadaClientes.java
* Funcao...........: Thread responsavel por gerar novas threads de 'Cliente' 
* em intervalos de tempo controlados por um slider.
*************************************************************** */
package model;

import controller.ControllerTela2;

public class ChegadaClientes extends Thread {
  public static volatile boolean threadRun = true;
  private ControllerTela2 controller;

  /*
   * ***************************************************************
   * Metodo: Construtor ChegadaClientes
   * Funcao: Inicializa o objeto recebendo uma referencia ao controller
   * principal para poder se comunicar com ele.
   * Parametros: ControllerTela2 controller - a referencia ao controller.
   * Retorno: Nenhum
   */
  public ChegadaClientes(ControllerTela2 controller) {
    this.controller = controller;
  }

  /*
   * ***************************************************************
   * Metodo: run
   * Funcao: O ciclo de vida da thread. Em um loop infinito, verifica se
   * a simulacao esta pausada. Se nao estiver, verifica se o slider
   * esta no minimo para pausar a geracao. Caso contrario, cria uma
   * nova thread Cliente e dorme por um tempo determinado pelo slider.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  @Override
  public void run() {
    while (threadRun) {
      try {
        while (ControllerTela2.isPaused) {
          sleep(200);
        }

        // Supondo que o maximo do slider eh 4000
        if (controller.getClienteChegando() >= 4000) {
          sleep(500);
          continue;
        }

        new Cliente(controller).start();

        sleep(controller.getClienteChegando());
      } catch (InterruptedException e) {
        threadRun = false;
      }
    }
  }
}