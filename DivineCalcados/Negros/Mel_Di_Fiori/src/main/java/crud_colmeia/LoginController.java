package crud_colmeia;

import auth.Autenticador;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Usuario;

public class LoginController {
    
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private CheckBox checkLembrar;
    @FXML private VBox loginContainer;
    @FXML private Label labelMensagem;
    
    private static Usuario usuarioLogado;
    
    @FXML
    public void initialize() {
        System.out.println("✅ LoginController inicializado");
        
        // Efeito de fade in na inicialização
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), loginContainer);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
        
        // Criar usuário padrão se necessário
        try {
            Autenticador.criarUsuarioPadrao();
        } catch (Exception e) {
            System.out.println("❌ Erro ao criar usuário padrão: " + e.getMessage());
        }
        
        // Limpar mensagem
        labelMensagem.setText("");
        
        // Configurar ação do Enter no password field
        txtPassword.setOnAction(e -> fazerLogin());
    }
    
    /**
     * Método executado ao clicar no botão de login
     */
    @FXML
    private void fazerLogin() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();
        
        System.out.println("🔐 Tentando login com usuário: " + username);
        
        if (username.isEmpty() || password.isEmpty()) {
            mostrarErro("Por favor, preencha todos os campos.");
            return;
        }
        
        try {
            Usuario usuario = Autenticador.autenticar(username, password);
            
            if (usuario != null) {
                usuarioLogado = usuario;
                System.out.println("✅ Login bem-sucedido para: " + usuario.getNome());
                abrirSistema();
            } else {
                mostrarErro("Usuário ou senha incorretos.");
                System.out.println("❌ Login falhou para: " + username);
            }
            
        } catch (Exception e) {
            mostrarErro("Erro ao conectar com o banco de dados: " + e.getMessage());
            System.out.println("❌ Erro na autenticação: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Abre o sistema principal após login bem-sucedido
     */
    private void abrirSistema() {
        try {
            // Fecha a tela de login
            Stage stageLogin = (Stage) txtUsername.getScene().getWindow();
            
            // Carrega o sistema principal
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/MainLayout.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/globalStyle/style.css").toExternalForm());
            
            Stage stagePrincipal = new Stage();
            stagePrincipal.setTitle("Divine Calçados - Gerenciamento de Estoque");
            stagePrincipal.setScene(scene);
            stagePrincipal.setMaximized(true);
            
            // Mostra o sistema principal e fecha o login
            stagePrincipal.show();
            stageLogin.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao iniciar o sistema: " + e.getMessage());
            
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro");
            alert.setHeaderText("Não foi possível abrir o sistema");
            alert.setContentText("Erro: " + e.getMessage());
            alert.showAndWait();
        }
    }
    
    /**
     * Mostra mensagem de erro
     */
    private void mostrarErro(String mensagem) {
        labelMensagem.setText(mensagem);
        labelMensagem.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }
    
    /**
     * Método para recuperar senha
     */
    @FXML
    private void recuperarSenha() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Recuperar Senha");
        alert.setHeaderText("Funcionalidade em Desenvolvimento");
        alert.setContentText("Entre em contato com o administrador do sistema.");
        alert.showAndWait();
    }
    
    /**
     * Getter para o usuário logado
     */
    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }
    
    /**
     * Limpa os campos do formulário
     */
    public void limparCampos() {
        txtUsername.clear();
        txtPassword.clear();
        labelMensagem.setText("");
    }
}