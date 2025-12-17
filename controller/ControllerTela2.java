/* ***************************************************************
* Autora............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 10/06/2025
* Ultima alteracao.: 18/06/2025
* Nome.............: ControllerTela2.java
* Funcao...........: Principal classe controladora da simulacao. Gerencia 
* todos os elementos da interface, os semaforos e o estado geral.
*************************************************************** */
package controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.concurrent.Semaphore;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Cabeleleira;
import model.ChegadaClientes;
import model.Cliente;

@SuppressWarnings("unused")

public class ControllerTela2 implements Initializable {

  @FXML
  private ImageView cliente1, cliente2, cliente3, cliente4, cliente5, cabeleleiraAcordada, cabeleleiraDormindo,
      clienteSentada, clientePronta1, clientePronta2, clientePronta3, clienteFalando;
  @FXML
  private Slider sliderCabeleleira, sliderCliente;
  @FXML
  private Button bttFechaTela2, bttRecomecar, bttVoltarTela1, bttPause;

  private Cabeleleira cabeleleiraObj;
  private ChegadaClientes chegadaClientesObj;
  private Stage stage;
  private Scene scene;
  private Parent root;

  public static final int CHAIRS = 5;
  public static Semaphore customers, barbers, mutex, corteFinalizado;
  public static int waiting;
  public static volatile boolean isPaused = false;
  private boolean threadsIniciadas = false;

  /*
   * ***************************************************************
   * Metodo: initialize
   * Funcao: Metodo padrao do JavaFX. Eh chamado uma unica vez quando a
   * tela eh carregada. Delega a inicializacao da simulacao.
   * Parametros: URL location, ResourceBundle resources - fornecidos pelo JavaFX.
   * Retorno: void
   */
  @Override
  public void initialize(URL location, ResourceBundle resources) {
    inicializarSimulacao();
  }

  /*
   * ***************************************************************
   * Metodo: inicializarSimulacao
   * Funcao: Prepara o ambiente para uma execucao nova ou reiniciada.
   * Para as threads antigas (se existirem), reinicia os semaforos e
   * variaveis de controle, cria e inicia novas threads e
   * reseta a interface.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  private void inicializarSimulacao() {
    pararThreadsAnteriores();

    customers = new Semaphore(0);
    barbers = new Semaphore(0);
    mutex = new Semaphore(1);
    corteFinalizado = new Semaphore(0);
    waiting = 0;
    isPaused = false;

    cabeleleiraObj = new Cabeleleira(this);
    chegadaClientesObj = new ChegadaClientes(this);

    Cabeleleira.threadRun = true;
    ChegadaClientes.threadRun = true;
    Cliente.threadRun = true;

    cabeleleiraObj.start();
    chegadaClientesObj.start();

    resetarUI();
  }

  /*
   * ***************************************************************
   * Metodo: pararThreadsAnteriores
   * Funcao: Garante que todas as threads de uma simulacao anterior
   * sejam paradas de forma segura, esperando que elas terminem
   * completamente com o comando 'join()'.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  private void pararThreadsAnteriores() {
    Cabeleleira.threadRun = false;
    ChegadaClientes.threadRun = false;
    Cliente.threadRun = false;

    if (cabeleleiraObj != null)
      cabeleleiraObj.interrupt();
    if (chegadaClientesObj != null)
      chegadaClientesObj.interrupt();

    try {
      if (cabeleleiraObj != null)
        cabeleleiraObj.join();
      if (chegadaClientesObj != null)
        chegadaClientesObj.join();
    } catch (InterruptedException e) {
      System.err.println("Erro ao esperar threads terminarem.");
    }
  }

  /*
   * ***************************************************************
   * Metodo: resetarUI
   * Funcao: Coloca todos os elementos visuais (ImageViews) da tela em
   * seu estado inicial, que geralmente eh invisivel, com excecao
   * da cabeleireira dormindo. Garante uma tela limpa no inicio.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  private void resetarUI() {
    Platform.runLater(() -> {
      ImageView[] todasAsCadeiras = { cliente1, cliente2, cliente3, cliente4, cliente5 };
      for (ImageView cadeira : todasAsCadeiras)
        cadeira.setVisible(false);

      clienteSentada.setVisible(false);
      clientePronta1.setVisible(false);
      clientePronta2.setVisible(false);
      clientePronta3.setVisible(false);
      clienteFalando.setVisible(false);
      cabeleleiraAcordada.setVisible(false);
      cabeleleiraDormindo.setVisible(true);
    });
  }

  /*
   * ***************************************************************
   * Metodo: atualizarFilaVisual
   * Funcao: Desenha a fila de espera na tela. Ele percorre as 5 cadeiras
   * e torna visivel um numero de clientes igual a variavel 'waiting'.
   * Este eh o metodo responsavel por fazer a fila "crescer" e "diminuir".
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  public void atualizarFilaVisual() {
    Platform.runLater(() -> {
      ImageView[] todasAsCadeiras = { cliente1, cliente2, cliente3, cliente4, cliente5 };
      for (int i = 0; i < CHAIRS; i++) {
        todasAsCadeiras[i].setVisible(i < waiting);
      }
    });
  }

  /*
   * ***************************************************************
   * Metodo: animarAtendimento
   * Funcao: Controla a animacao de quando uma cliente senta na cadeira
   * principal para ser atendida. Mostra a cabeleireira acordada
   * e a cliente sentada.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  public void animarAtendimento() {
    Platform.runLater(() -> {
      clienteSentada.setVisible(true);
      cabeleleiraDormindo.setVisible(false);
      cabeleleiraAcordada.setVisible(true);
    });
  }

  /*
   * ***************************************************************
   * Metodo: animarFimDeAtendimento
   * Funcao: Controla a animacao de quando um corte de cabelo termina.
   * Esconde a cliente da cadeira principal e mostra uma das imagens
   * de "cliente pronta". Apos 2 segundos, esconde a cliente pronta
   * e libera o semaforo 'corteFinalizado' para a cabeleireira.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  public void animarFimDeAtendimento() {
    Platform.runLater(() -> {
      clienteSentada.setVisible(false);
      int random = (int) (Math.random() * 3);
      ImageView clientePronta = (random == 0) ? clientePronta1 : (random == 1) ? clientePronta2 : clientePronta3;
      clientePronta.setVisible(true);

      PauseTransition saida = new PauseTransition(Duration.seconds(2));
      saida.setOnFinished(e -> {
        clientePronta.setVisible(false);
        corteFinalizado.release();
      });
      saida.play();
    });
  }

  /*
   * ***************************************************************
   * Metodo: mostrarSalaoCheio
   * Funcao: Torna a imagem do balao de "salao cheio" visivel ou invisivel.
   * Eh chamado pela Cliente quando a fila esta cheia, e pela
   * Cabeleireira quando uma vaga eh liberada.
   * Parametros: boolean mostrar - 'true' para mostrar, 'false' para esconder.
   * Retorno: void
   */
  public void mostrarSalaoCheio(boolean mostrar) {
    Platform.runLater(() -> clienteFalando.setVisible(mostrar));
  }

  /*
   * ***************************************************************
   * Metodo: cabeleireiraDorme
   * Funcao: Controla a animacao para mostrar a cabeleireira dormindo e
   * esconder a imagem dela acordada.
   * Parametros: Nao ha parametros.
   * Retorno: void
   */
  public void cabeleireiraDorme() {
    Platform.runLater(() -> {
      cabeleleiraAcordada.setVisible(false);
      cabeleleiraDormindo.setVisible(true);
    });
  }

  /*
   * ***************************************************************
   * Metodo: bttPause
   * Funcao: Acao do botao de Pause/Resume. Inverte o valor da variavel
   * booleana 'isPaused', que eh verificada por todas as threads.
   * Parametros: ActionEvent event - O evento de clique do botao.
   * Retorno: void
   */
  @FXML
  private void bttPause(ActionEvent event) {
    isPaused = !isPaused;
  }

  /*
   * ***************************************************************
   * Metodo: bttRecomecar
   * Funcao: Acao do botao de Recomecar. Chama o metodo 'inicializarSimulacao'
   * para resetar todo o processo e tambem reseta a posicao dos sliders.
   * Parametros: ActionEvent event - O evento de clique do botao.
   * Retorno: void
   */
  @FXML
  private void bttRecomecar(ActionEvent e) {
    inicializarSimulacao();
    sliderCliente.setValue(sliderCliente.getMin() + (sliderCliente.getMax() - sliderCliente.getMin()) / 2);
    sliderCabeleleira
        .setValue(sliderCabeleleira.getMin() + (sliderCabeleleira.getMax() - sliderCabeleleira.getMin()) / 2);
  }

  /*
   * ***************************************************************
   * Metodo: bttVoltarTela1
   * Funcao: Acao do botao Voltar. Para todas as threads e carrega a
   * primeira tela (tela1.fxml).
   * Parametros: ActionEvent event - O evento de clique do botao.
   * Retorno: void
   */
  @FXML
  public void bttVoltarTela1(ActionEvent e) throws IOException {
    pararThreadsAnteriores();
    Stage stage = (Stage) bttVoltarTela1.getScene().getWindow();
    Parent root = FXMLLoader.load(getClass().getResource("/view/tela1.fxml"));
    Scene scene = new Scene(root);
    stage.setScene(scene);
    stage.show();
  }

  /*
   * ***************************************************************
   * Metodo: bttFechaTela2
   * Funcao: Acao do botao Fechar. Para todas as threads e encerra a
   * aplicacao.
   * Parametros: ActionEvent event - O evento de clique do botao.
   * Retorno: void
   */
  @FXML
  private void bttFechaTela2(ActionEvent e) {
    pararThreadsAnteriores();
    System.exit(0);
  }

  /*
   * ***************************************************************
   * Metodo: getClienteChegando
   * Funcao: Le o valor do slider de clientes e o inverte. Quanto maior
   * o valor no slider (mais a direita), menor o tempo de sleep,
   * gerando clientes mais rapido.
   * Parametros: Nao ha parametros.
   * Retorno: int - o tempo de espera para gerar um novo cliente.
   */
  public int getClienteChegando() {
    return (int) (sliderCliente.getMax() + sliderCliente.getMin() - sliderCliente.getValue());
  }

  /*
   * ***************************************************************
   * Metodo: getVelocidadeCorte
   * Funcao: Le o valor do slider da cabeleireira e o inverte. Quanto maior
   * o valor no slider (mais a direita), menor o tempo de sleep,
   * significando um corte de cabelo mais rapido.
   * Parametros: Nao ha parametros.
   * Retorno: int - o tempo de duracao do corte em milissegundos.
   */
  public int getVelocidadeCorte() {
    return (int) (sliderCabeleleira.getMax() + sliderCabeleleira.getMin() - sliderCabeleleira.getValue());
  }
}