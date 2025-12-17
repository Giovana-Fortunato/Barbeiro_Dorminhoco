/* ***************************************************************
* Autora............: Giovana Fortunato Costa Gomes
* Matricula........: 202410206
* Inicio...........: 10/06/2025
* Ultima alteracao.: 18/06/2025
* Nome.............: ControllerTela1.java
* Funcao...........: Controla os eventos da tela inicial, como o botao para
* comecar a simulacao e o botao para fechar.
*************************************************************** */

package controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class ControllerTela1 implements Initializable {
    @FXML private Button bttComecar;
    @FXML private Button bttFecharTela1;

    /* ***************************************************************
    * Metodo: initialize
    * Funcao: Metodo padrao do JavaFX chamado automaticamente apos o
    * arquivo FXML ser carregado. Usado para inicializacoes.
    * Parametros: URL location, ResourceBundle resources - fornecidos pelo JavaFX.
    * Retorno: void
    *************************************************************** */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Nenhuma inicializacao especifica eh necessaria nesta tela.
    }

    /* ***************************************************************
    * Metodo: bttComecar
    * Funcao: Define a acao do botao 'Comecar'. Carrega o arquivo FXML
    * da segunda tela (a simulacao) e troca a cena da janela
    * principal para exibir a tela da simulacao.
    * Parametros: ActionEvent event - O evento de clique do botao.
    * Retorno: void
    *************************************************************** */
    @FXML
    public void bttComecar(ActionEvent e) throws IOException {
        Stage stage = (Stage) bttComecar.getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("/view/tela2.fxml"));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    /* ***************************************************************
    * Metodo: bttFecharTela1
    * Funcao: Define a acao do botao 'Fechar'. Encerra completamente
    * a aplicacao Java.
    * Parametros: ActionEvent event - O evento de clique do botao.
    * Retorno: void
    *************************************************************** */
    @FXML
    private void bttFecharTela1(ActionEvent e) {
        System.exit(0);
    }
}