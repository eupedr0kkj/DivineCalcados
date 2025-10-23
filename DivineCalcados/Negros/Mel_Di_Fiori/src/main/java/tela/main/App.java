package tela.main;

// Importa a classe base do JavaFX para iniciar a aplicação
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * 🚀 App.java
 * --------------------------------------------------------
 * Classe principal do sistema "Divine Calçados".
 *
 * Esta é a porta de entrada da aplicação JavaFX.
 * Ela inicia com a tela de login e depois carrega o sistema principal.
 */
public class App extends Application {

    /**
     * Este método é automaticamente chamado ao iniciar a aplicação.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("🚀 Iniciando aplicação Divine Calçados...");
            
            // Carrega a tela de login primeiro
            Parent root = FXMLLoader.load(getClass().getResource("/telas/view/TelaLogin.fxml"));
            
            // Cria uma cena com o layout carregado
            Scene scene = new Scene(root);
            
            // Adiciona o arquivo CSS para estilizar os componentes
            scene.getStylesheets().add(getClass().getResource("/globalStyle/style.css").toExternalForm());

            // Define o título da janela de login
            primaryStage.setTitle("Divine Calçados - Login");

            // Define a cena que será exibida dentro da janela
            primaryStage.setScene(scene);

            // Impedir redimensionamento da tela de login
            primaryStage.setResizable(false);

            // Centraliza a janela na tela
            primaryStage.centerOnScreen();

            // Exibe a janela
            primaryStage.show();
            
            System.out.println("✅ Tela de login carregada com sucesso!");

        } catch (Exception e) {
            System.err.println("❌ Erro crítico ao iniciar a aplicação:");
            e.printStackTrace();
            
            // Mostra mensagem de erro
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro de Inicialização");
            alert.setHeaderText("Não foi possível iniciar o sistema");
            alert.setContentText("Erro: " + e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Método main, chamado quando o programa é executado.
     */
    public static void main(String[] args) {
        System.out.println("🔧 Iniciando Divine Calçados...");
        launch(args); // Inicia a aplicação JavaFX (chama o start())
    }
}