package crud_colmeia;

// Importa o DAO genérico para salvar no banco
import java.time.LocalDate;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import model.Colmeia;

/**
 * 🚀 ColmeiaCreateController ----------------------------------------- Este
 * controller gerencia a tela de cadastro de colmeias. Ele coleta os dados
 * preenchidos pelo usuário e os salva no banco, além de configurar os campos
 * como ComboBox e Spinner na inicialização.
 */
public class ColmeiaCreateController {

	// Campo de texto para o número da colmeia
	@FXML
	private TextField txtNumero;

	// Campo para selecionar a data de instalação
	@FXML
	private DatePicker dateInstalacao;

	// Campo de texto para localização da colmeia
	@FXML
	private TextField txtLocalizacao;

	// ComboBox para selecionar a situação da colmeia
	@FXML
	private ComboBox<String> comboSituacao;

	// ComboBox para selecionar o tipo da colmeia
	@FXML
	private ComboBox<String> comboTipo;

	// Spinner para escolher o número de quadros
	@FXML
	private Spinner<Integer> spinnerNumeroQuadros;

	// Área de texto para observações adicionais
	@FXML
	private TextArea txtObservacoes;

	// Campo para valor unitário
	@FXML
	private TextField txtValor;

	// Variável para armazenar a colmeia em edição
	private Colmeia colmeiaEmEdicao;
	private boolean modoEdicao = false;

	/**
	 * Este método é automaticamente chamado ao carregar o FXML. Ele configura os
	 * ComboBox e o Spinner com valores padrão.
	 */
	@FXML
	public void initialize() {
		// Adiciona opções ao ComboBox de situação
		comboSituacao.getItems().addAll("Couro", "Borracha", "Tecido", "Camurça", "Microfibra");

		// Adiciona opções ao ComboBox de tipo
		comboTipo.getItems().addAll("Alpargata", "Bota", "Chinelo", "Chuteira", "Galocha", "Tênis", "Sapatilha", "Mocassim", "Sapato");

		// Configura o spinner: mínimo 0, máximo 1000, valor inicial 10
		SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 10);
		spinnerNumeroQuadros.setValueFactory(valueFactory);

		// Configura o campo de valor para aceitar apenas números
		txtValor.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.matches("\\d*(\\.\\d{0,2})?")) {
				txtValor.setText(oldValue);
			} else {
				validarValorUnitario(newValue);
			}
		});

		// Adicionar validação em tempo real para o campo de modelo
		txtNumero.textProperty().addListener((observable, oldValue, newValue) -> {
			validarModeloUnico(newValue);
		});

		// Validação para data não futura
		dateInstalacao.valueProperty().addListener((observable, oldValue, newValue) -> {
			validarDataNaoFutura(newValue);
		});

		// Validação para quantidade
		spinnerNumeroQuadros.valueProperty().addListener((observable, oldValue, newValue) -> {
			validarQuantidade(newValue);
		});

		// Validação para observações
		txtObservacoes.textProperty().addListener((observable, oldValue, newValue) -> {
			validarObservacoes(newValue);
		});
	}

	/**
	 * Validação em tempo real para modelo único
	 */
	private void validarModeloUnico(String modelo) {
		if (modelo == null || modelo.trim().isEmpty()) {
			limparBordaVermelha(txtNumero);
			return;
		}

		Long idIgnorar = modoEdicao && colmeiaEmEdicao != null ? colmeiaEmEdicao.getId() : null;
		boolean modeloExiste = ValidadorEstoque.modeloJaExiste(modelo, idIgnorar);

		if (modeloExiste) {
			txtNumero.setStyle("-fx-border-color: #ff9900; -fx-border-width: 2;");
			// Amarelo para aviso (não é erro, mas precisa de atenção)
		} else {
			limparBordaVermelha(txtNumero);
		}
	}

	/**
	 * Validação em tempo real para data não futura
	 */
	private void validarDataNaoFutura(LocalDate data) {
		if (data != null && ValidadorEstoque.dataEhFutura(data)) {
			dateInstalacao.setStyle("-fx-border-color: red; -fx-border-width: 2;");
		} else {
			limparBordaVermelha(dateInstalacao);
		}
	}

	/**
	 * Validação em tempo real para valor unitário
	 */
	private void validarValorUnitario(String valorTexto) {
		if (valorTexto == null || valorTexto.trim().isEmpty()) {
			limparBordaVermelha(txtValor);
			return;
		}

		try {
			Double valor = Double.parseDouble(valorTexto);
			if (!ValidadorEstoque.valorValido(valor)) {
				txtValor.setStyle("-fx-border-color: red; -fx-border-width: 2;");
			} else {
				limparBordaVermelha(txtValor);
			}
		} catch (NumberFormatException e) {
			txtValor.setStyle("-fx-border-color: red; -fx-border-width: 2;");
		}
	}

	/**
	 * Validação em tempo real para quantidade
	 */
	private void validarQuantidade(Integer quantidade) {
		if (quantidade != null && !ValidadorEstoque.quantidadeValida(quantidade)) {
			spinnerNumeroQuadros.setStyle("-fx-border-color: red; -fx-border-width: 2;");
		} else {
			limparBordaVermelha(spinnerNumeroQuadros);
		}
	}

	/**
	 * Validação em tempo real para observações
	 */
	private void validarObservacoes(String texto) {
		if (texto != null && !ValidadorEstoque.textoValido(texto, 2000)) {
			txtObservacoes.setStyle("-fx-border-color: red; -fx-border-width: 2;");
		} else {
			limparBordaVermelha(txtObservacoes);
		}
	}

	/**
	 * Método para carregar os dados de uma colmeia para edição
	 */
	public void carregarColmeiaParaEdicao(Colmeia colmeia) {
		this.colmeiaEmEdicao = colmeia;
		this.modoEdicao = true;
		
		// Preenche os campos com os dados da colmeia
		txtNumero.setText(colmeia.getIdentificacao());
		dateInstalacao.setValue(colmeia.getDataInstalacao());
		txtLocalizacao.setText(colmeia.getLocalizacao());
		comboTipo.setValue(colmeia.getTipo());
		comboSituacao.setValue(colmeia.getStatus());
		spinnerNumeroQuadros.getValueFactory().setValue(colmeia.getNumeroQuadros());
		
		// Preenche o valor unitário
		if (colmeia.getValorUnitario() != null) {
			txtValor.setText(String.valueOf(colmeia.getValorUnitario()));
		} else {
			txtValor.clear();
		}
		
		// Trata observações nulas
		if (colmeia.getObservacoes() != null) {
			txtObservacoes.setText(colmeia.getObservacoes());
		} else {
			txtObservacoes.clear();
		}

		// Executa validações nos campos carregados
		validarModeloUnico(colmeia.getIdentificacao());
		validarDataNaoFutura(colmeia.getDataInstalacao());
		validarQuantidade(colmeia.getNumeroQuadros());
		if (colmeia.getValorUnitario() != null) {
			validarValorUnitario(String.valueOf(colmeia.getValorUnitario()));
		}
		if (colmeia.getObservacoes() != null) {
			validarObservacoes(colmeia.getObservacoes());
		}
	}

	/**
	 * Método para limpar o estilo visual de erro nos campos (remover borda
	 * vermelha).
	 */
	private void limparEstiloErro() {
		limparBordaVermelha(txtNumero);
		limparBordaVermelha(txtLocalizacao);
		limparBordaVermelha(comboTipo);
		limparBordaVermelha(comboSituacao);
		limparBordaVermelha(dateInstalacao);
		limparBordaVermelha(spinnerNumeroQuadros);
		limparBordaVermelha(txtObservacoes);
		limparBordaVermelha(txtValor);
	}

	private void colocarBordaVermelha(Control campo) {
		campo.setStyle("-fx-border-color: red; -fx-border-width: 2;");
	}

	private void limparBordaVermelha(Control campo) {
		campo.setStyle(""); // Remove estilo inline para voltar ao normal
	}

	/**
	 * Validação com realce visual dos campos obrigatórios. Retorna true se todos
	 * ok, ou false se há erros.
	 */
	private boolean validarCamposComVisual() {
		limparEstiloErro();

		boolean valido = true;

		if (txtNumero.getText() == null || txtNumero.getText().trim().isEmpty()) {
			colocarBordaVermelha(txtNumero);
			valido = false;
		}

		if (txtLocalizacao.getText() == null || txtLocalizacao.getText().trim().isEmpty()) {
			colocarBordaVermelha(txtLocalizacao);
			valido = false;
		}

		if (comboTipo.getValue() == null || comboTipo.getValue().trim().isEmpty()) {
			colocarBordaVermelha(comboTipo);
			valido = false;
		}

		if (comboSituacao.getValue() == null || comboSituacao.getValue().trim().isEmpty()) {
			colocarBordaVermelha(comboSituacao);
			valido = false;
		}

		if (dateInstalacao.getValue() == null) {
			colocarBordaVermelha(dateInstalacao);
			valido = false;
		}

		return valido;
	}

	/**
	 * Validação completa antes de salvar
	 */
	private ValidacaoResultado validarAntesDeSalvar() {
		ValidacaoResultado resultado = new ValidacaoResultado();
		
		// Validação de campos obrigatórios (já existente)
		if (!validarCamposComVisual()) {
			resultado.adicionarErro("• Preencha todos os campos obrigatórios.");
			return resultado;
		}

		String modelo = txtNumero.getText().trim();
		LocalDate data = dateInstalacao.getValue();
		String valorTexto = txtValor.getText().trim();
		int quantidade = spinnerNumeroQuadros.getValue();
		String observacoes = txtObservacoes.getText();

		// Valida modelo único
		Long idIgnorar = modoEdicao && colmeiaEmEdicao != null ? colmeiaEmEdicao.getId() : null;
		if (ValidadorEstoque.modeloJaExiste(modelo, idIgnorar)) {
			resultado.adicionarErro("• Já existe um modelo cadastrado com este nome: '" + modelo + "'");
			colocarBordaVermelha(txtNumero);
		}

		// Valida data não futura
		if (ValidadorEstoque.dataEhFutura(data)) {
			resultado.adicionarErro("• A data de instalação não pode ser futura.");
			colocarBordaVermelha(dateInstalacao);
		}

		// Valida quantidade
		if (!ValidadorEstoque.quantidadeValida(quantidade)) {
			resultado.adicionarErro("• Quantidade deve estar entre 0 e 1000 unidades.");
			colocarBordaVermelha(spinnerNumeroQuadros);
		}

		// Valida valor unitário
		if (!valorTexto.isEmpty()) {
			try {
				Double valor = Double.parseDouble(valorTexto);
				if (!ValidadorEstoque.valorValido(valor)) {
					resultado.adicionarErro("• Valor unitário deve estar entre R$ 0,00 e R$ 100.000,00.");
					colocarBordaVermelha(txtValor);
				}
			} catch (NumberFormatException e) {
				resultado.adicionarErro("• Valor unitário deve ser um número válido (ex: 249.90).");
				colocarBordaVermelha(txtValor);
			}
		}

		// Valida observações
		if (!ValidadorEstoque.textoValido(observacoes, 2000)) {
			resultado.adicionarErro("• Observações não podem exceder 2000 caracteres.");
			colocarBordaVermelha(txtObservacoes);
		}

		return resultado;
	}

	/**
	 * Método executado ao clicar no botão "Salvar".
	 * Agora funciona tanto para cadastro quanto para edição.
	 */
	@FXML
	private void salvarColmeia() {
		try {
			// Executa validações completas
			ValidacaoResultado validacao = validarAntesDeSalvar();
			
			if (!validacao.isValido()) {
				Alert alerta = new Alert(Alert.AlertType.ERROR);
				alerta.setTitle("Erro de Validação");
				alerta.setHeaderText("Não foi possível salvar o estoque");
				alerta.setContentText(validacao.getMensagensErro());
				alerta.showAndWait();
				return;
			}

			// Coleta os dados dos campos
			String numero = txtNumero.getText();
			LocalDate data = dateInstalacao.getValue();
			String local = txtLocalizacao.getText();
			String situacao = comboSituacao.getValue();
			String tipo = comboTipo.getValue();
			int numeroQuadros = spinnerNumeroQuadros.getValue();
			String obs = txtObservacoes.getText().trim();
			
			// Coleta o valor unitário (pode ser nulo)
			Double valorUnitario = null;
			if (!txtValor.getText().trim().isEmpty()) {
				valorUnitario = Double.parseDouble(txtValor.getText());
			}

			if (modoEdicao && colmeiaEmEdicao != null) {
				// MODO EDIÇÃO: Atualiza a colmeia existente
				colmeiaEmEdicao.setIdentificacao(numero);
				colmeiaEmEdicao.setDataInstalacao(data);
				colmeiaEmEdicao.setLocalizacao(local);
				colmeiaEmEdicao.setStatus(situacao);
				colmeiaEmEdicao.setTipo(tipo);
				colmeiaEmEdicao.setNumeroQuadros(numeroQuadros);
				colmeiaEmEdicao.setObservacoes(obs.isEmpty() ? null : obs);
				colmeiaEmEdicao.setValorUnitario(valorUnitario);
				
				new DAO<>(Colmeia.class).atualizarTransacional(colmeiaEmEdicao);
				
				Alert alerta = new Alert(Alert.AlertType.INFORMATION);
				alerta.setTitle("Estoque de calçados");
				alerta.setHeaderText("Sucesso");
				alerta.setContentText("Estoque atualizado com sucesso!");
				alerta.showAndWait();
				
			} else {
				// MODO CADASTRO: Cria nova colmeia
				Colmeia nova = new Colmeia(numero, local, tipo, situacao, data, numeroQuadros, 
					obs.isEmpty() ? null : obs, valorUnitario);
				new DAO<>(Colmeia.class).incluirTransacional(nova);
				
				Alert alerta = new Alert(Alert.AlertType.INFORMATION);
				alerta.setTitle("Estoque de calçados");
				alerta.setHeaderText("Sucesso");
				alerta.setContentText("Estoque cadastrado com sucesso!");
				alerta.showAndWait();
				
				limparCampos();
			}
			
			// Volta para a lista após salvar
			voltarParaLista();

		} catch (Exception e) {
			e.printStackTrace();
			Alert alerta = new Alert(Alert.AlertType.ERROR);
			alerta.setTitle("Erro");
			alerta.setHeaderText("Falha ao salvar");
			alerta.setContentText("Erro: " + e.getMessage());
			alerta.showAndWait();
		}
	}

	/**
	 * Método para voltar para a tela de lista
	 */
	@FXML
	private void voltarParaLista() {
		try {
			Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaListaColmeia.fxml"));
			StackPane painel = (StackPane) txtNumero.getScene().lookup("#painelConteudo");
			painel.getChildren().setAll(tela);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Limpa todos os campos da tela, deixando prontos para um novo cadastro.
	 */
	@FXML
	private void limparCampos() {
		txtNumero.clear();
		dateInstalacao.setValue(null);
		txtLocalizacao.clear();
		comboSituacao.setValue(null);
		comboTipo.setValue(null);
		spinnerNumeroQuadros.getValueFactory().setValue(10);
		txtObservacoes.clear();
		txtValor.clear(); // Limpa o campo de valor
		
		// Limpa estilos de validação
		limparEstiloErro();
		
		// Reseta o modo de edição
		modoEdicao = false;
		colmeiaEmEdicao = null;
	}

	/**
	 * Botão Cancelar - volta para a lista
	 */
	@FXML
	private void cancelar() {
		voltarParaLista();
	}
}