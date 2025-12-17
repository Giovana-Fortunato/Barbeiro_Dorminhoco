/* ***************************************************************
* Autora............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 10/06/2025
* Ultima alteracao.: 18/06/2025
* Nome.............: Principal.java
* Funcao...........: Classe principal que inicia a aplicacao JavaFX e carrega a primeira tela.
*************************************************************** */


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.application.Platform;
import controller.ControllerTela1;
import controller.ControllerTela2;

@SuppressWarnings("unused")
public class Principal extends Application {

  /*
   * ***************************************************************
   * Metodo: main
   * Funcao: Ponto de entrada principal do programa Java. Ele chama o
   * metodo launch() do JavaFX para iniciar a aplicacao.
   * Parametros: String[] args - argumentos de linha de comando, nao utilizados
   * neste projeto.
   * Retorno: void
   */
  public static void main(String[] args) {
    launch(args);
  }

  /*
   * ***************************************************************
   * Metodo: start
   * Funcao: Eh o metodo principal do ciclo de vida do JavaFX. Ele eh chamado
   * apos o launch() e eh responsavel por configurar e exibir a
   * janela principal (Stage) da aplicacao.
   * Parametros: Stage primaryStage - A janela principal da aplicacao, fornecida
   * pelo JavaFX.
   * Retorno: void
   * *****************************************************************************
   * *
   */
  @Override
  public void start(Stage primaryStage) throws Exception {
    Parent root = FXMLLoader.load(getClass().getResource("/view/tela1.fxml"));
    Scene scene = new Scene(root);
    Image icon = new Image("/imagens/icone.png");

    primaryStage.getIcons().add(icon);
    primaryStage.setTitle("Barbeiro Dorminhoco");
    primaryStage.setScene(scene);
    primaryStage.setResizable(false);
    primaryStage.show();

    primaryStage.setOnCloseRequest(e -> {
      Platform.exit();
      System.exit(0);
    });
  }
}