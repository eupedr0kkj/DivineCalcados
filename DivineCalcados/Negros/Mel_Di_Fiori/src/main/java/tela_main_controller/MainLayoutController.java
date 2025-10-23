package tela_main_controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * 🚀 MainLayoutController ----------------------------------------- Este controller
 * gerencia o menu lateral do sistema. Ele troca as telas exibidas no painel
 * central dinamicamente, permitindo a navegação entre Dashboard, Cadastro de
 * Colmeia, etc.
 */

public class MainLayoutController {

	@FXML
	private Label labelRelogio;

	// StackPane é um painel onde as telas são "empilhadas".
	// Aqui, ele funciona como "conteúdo principal" da aplicação.
	@FXML
	private StackPane painelConteudo;

	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM, HH:mm", Locale.forLanguageTag("pt-BR"));


	// Esse método é chamado automaticamente quando o FXML é carregado
	@FXML
	public void initialize() {
		iniciarRelogio();
		abrirDashboard(); // Abre o dashboard logo no início

	}

	private void iniciarRelogio() {
	    Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0), _ -> {
	        LocalDateTime agora = LocalDateTime.now();
	        String textoFormatado = formatter.format(agora); // ex: "11 agosto, 15:40"

	        // Capitalizar a primeira letra do mês
	        String textoComMesMaiusculo = capitalizarMes(textoFormatado);

	        labelRelogio.setText(textoComMesMaiusculo);
	    }), new KeyFrame(Duration.seconds(60)));
	    timeline.setCycleCount(Animation.INDEFINITE);
	    timeline.play();
	}

	private String capitalizarMes(String texto) {
		if (texto == null || texto.isEmpty())
			return texto;

		// Exemplo de entrada: "11 agosto, 15:40"
		// Queremos: "11 Agosto, 15:40"
		String[] partes = texto.split(" ");
		if (partes.length < 2)
			return texto;

		// Capitaliza a primeira letra do mês (segunda parte, removendo vírgula)
		String mes = partes[1].replace(",", "");
		mes = mes.substring(0, 1).toUpperCase() + mes.substring(1);

		// Reconstroi o texto, mantendo o resto igual
		// partes[0] = dia, partes[1] = mês (sem vírgula)
		// o restante da string (a partir da vírgula) vai concatenado
		int indexVirgula = texto.indexOf(",");
		String resto = indexVirgula != -1 ? texto.substring(indexVirgula) : "";

		return partes[0] + " " + mes + resto;
	}

	/**
	 * Método chamado ao clicar no botão "Dashboard". Ele carrega a tela
	 * TelaDashboard.fxml dentro do painel.
	 */
	public void abrirDashboard() {
		carregarTela("/telas/view/TelaDashboard.fxml");
	}

	// No MainLayoutController, adicione este método:
/**
 * Método chamado ao clicar no botão "Relatórios".
 */
public void abrirRelatorios() {
    carregarTela("/telas/view/TelaRelatorios.fxml");
}

// No MainLayoutController.java, adicione este método:
// No MainLayoutController.java, adicione este método:



	/**
	 * Método chamado ao clicar no botão "Colmeias". Ele carrega a tela de cadastro
	 * de colmeia.
	 */
	public void abrirListaColmeia() {
	    carregarTela("/telas/view/TelaListaColmeia.fxml");
	}


	/**
	 * Este método centraliza o carregamento de qualquer FXML no painel de conteúdo
	 * (StackPane). Ele substitui a tela atual.
	 *
	 * @param caminho Caminho do arquivo FXML a ser carregado
	 */
	// Modifique o método carregarTela para manter a referência do controller
	private void carregarTela(String caminho) {
		try {
			System.out.println("Tentando carregar: " + caminho);
			
			FXMLLoader loader = new FXMLLoader(getClass().getResource(caminho));
			Node tela = loader.load();
			
			System.out.println("FXML carregado com sucesso");
			
			// Armazena o controller como userData para acesso posterior
			tela.setUserData(loader.getController());
			
			tela.setOpacity(0);
			painelConteudo.getChildren().setAll(tela);
			
			FadeTransition fade = new FadeTransition(Duration.millis(900), tela);
			fade.setFromValue(0);
			fade.setToValue(1);
			fade.play();
			
		} catch (Exception e) {
			System.out.println("ERRO ao carregar tela: " + caminho);
			e.printStackTrace();
			
			// Mostra mensagem de erro
			Label erroLabel = new Label("Erro ao carregar: " + e.getMessage());
			erroLabel.setStyle("-fx-text-fill: red; -fx-padding: 20; -fx-font-size: 14px;");
			painelConteudo.getChildren().setAll(erroLabel);
		}
	}



	/**
	 * Método chamado ao clicar no botão "Sair". Encerra a aplicação com segurança.
	 */
	@FXML
	private void sair() {
		Platform.exit();
	}
}
