package crud_colmeia;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import model.Colmeia;

public class ColmeiaListController {

    // =====================================
    // Elementos da tela vinculados pelo FXML
    @FXML private TableView<Colmeia> tableColmeias;
    @FXML private TableColumn<Colmeia, Long> colId;
    @FXML private TableColumn<Colmeia, String> colIdentificacao;
    @FXML private TableColumn<Colmeia, String> colLocalizacao;
    @FXML private TableColumn<Colmeia, String> colTipo;
    @FXML private TableColumn<Colmeia, String> colStatus;
    @FXML private TableColumn<Colmeia, String> colData;
    @FXML private TableColumn<Colmeia, Integer> colQuadros;

    // Lista observável para atualizar a TableView automaticamente
    private final ObservableList<Colmeia> dados = FXCollections.observableArrayList();

    // =====================================
    // Inicialização da tela
    @FXML
    public void initialize() {
        // Configura colunas da tabela
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colIdentificacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIdentificacao()));
        colLocalizacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLocalizacao()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTipo()));
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));

        // Coluna de Data com tratamento de valor nulo
        colData.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataInstalacao() != null
                    ? c.getValue().getDataInstalacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "Não definida" // Mostra texto se data for nula
            )
        );

        colQuadros.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getNumeroQuadros()));

        // Carrega os dados do banco
        carregarColmeias();
    }

    // =====================================
    // Carrega as colmeias do banco usando DAO
    private void carregarColmeias() {
        List<Colmeia> lista = new DAO<>(Colmeia.class).obterTodos(100, 0);
        dados.setAll(lista);          // Atualiza a lista observável
        tableColmeias.setItems(dados); // Atualiza a tabela
    }

    // =====================================
    // Botão Cadastrar
    @FXML
    private void abrirCadastro() {
        try {
            Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaCadastroColmeia.fxml"));
            StackPane painel = (StackPane) tableColmeias.getScene().lookup("#painelConteudo");
            painel.getChildren().setAll(tela); // Substitui conteúdo do painel
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =====================================
    // Botão Editar
    @FXML
    private void editarColmeia() {
        Colmeia selecionada = tableColmeias.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            new Alert(Alert.AlertType.WARNING, "Selecione uma colmeia para editar.").showAndWait();
            return;
        }
        
        try {
            // Carrega a tela de cadastro
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telas/view/TelaCadastroColmeia.fxml"));
            Node tela = loader.load();
            
            // Obtém o controller da tela de cadastro
            ColmeiaCreateController controller = loader.getController();
            
            // Preenche os campos com os dados da colmeia selecionada
            controller.carregarColmeiaParaEdicao(selecionada);
            
            // Substitui o conteúdo do painel
            StackPane painel = (StackPane) tableColmeias.getScene().lookup("#painelConteudo");
            painel.getChildren().setAll(tela);
            
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro ao abrir tela de edição: " + e.getMessage()).showAndWait();
        }
    }

    // =====================================
    // Método para atualizar o dashboard
    private void atualizarDashboard() {
        try {
            // Verifica se a cena e o painel existem
            if (tableColmeias.getScene() == null) {
                return;
            }
            
            StackPane painel = (StackPane) tableColmeias.getScene().lookup("#painelConteudo");
            if (painel != null && !painel.getChildren().isEmpty()) {
                Node node = painel.getChildren().get(0);
                if (node.getUserData() instanceof DashboardController) {
                    DashboardController controller = (DashboardController) node.getUserData();
                    controller.atualizarDados();
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao atualizar dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // =====================================
    // Botão Excluir - AGORA COM CONFIRMAÇÃO
    @FXML
    private void excluirColmeia() {
        Colmeia selecionada = tableColmeias.getSelectionModel().getSelectedItem();
        
        // Verifica se algum item foi selecionado
        if (selecionada == null) {
            Alert alertaSelecao = new Alert(AlertType.WARNING);
            alertaSelecao.setTitle("Nenhum item selecionado");
            alertaSelecao.setHeaderText("Selecione um estoque para excluir");
            alertaSelecao.setContentText("Por favor, selecione um item da tabela antes de clicar em Excluir.");
            alertaSelecao.showAndWait();
            return;
        }
        
        // Cria alerta de confirmação
        Alert alertaConfirmacao = new Alert(AlertType.CONFIRMATION);
        alertaConfirmacao.setTitle("Confirmar Exclusão");
        alertaConfirmacao.setHeaderText("Deseja realmente excluir este estoque?");
        alertaConfirmacao.setContentText(
            "Modelo: " + selecionada.getIdentificacao() + "\n" +
            "Marca: " + selecionada.getLocalizacao() + "\n" +
            "Tipo: " + selecionada.getTipo() + "\n" +
            "Quantidade: " + selecionada.getNumeroQuadros() + "\n\n" +
            "⚠️ Esta ação não pode ser desfeita!"
        );
        
        // Customiza os botões
        ButtonType botaoSim = new ButtonType("Sim, Excluir");
        ButtonType botaoCancelar = new ButtonType("Cancelar", ButtonType.CANCEL.getButtonData());
        alertaConfirmacao.getButtonTypes().setAll(botaoSim, botaoCancelar);
        
        // Mostra o alerta e aguarda a resposta
        Optional<ButtonType> resultado = alertaConfirmacao.showAndWait();
        
        // Se o usuário confirmou a exclusão
        if (resultado.isPresent() && resultado.get() == botaoSim) {
            try {
                // Executa a exclusão
                new DAO<>(Colmeia.class).removerPorIdTransacional(selecionada.getId());
                
                // Atualiza a tabela
                carregarColmeias();
                
                // Atualiza o dashboard
                atualizarDashboard();
                
                // Mostra mensagem de sucesso
                Alert alertaSucesso = new Alert(AlertType.INFORMATION);
                alertaSucesso.setTitle("Exclusão Concluída");
                alertaSucesso.setHeaderText("Estoque excluído com sucesso!");
                alertaSucesso.setContentText("O estoque foi removido do sistema.​");
                alertaSucesso.showAndWait();
                
            } catch (Exception e) {
                // Mostra mensagem de erro se algo der errado
                Alert alertaErro = new Alert(AlertType.ERROR);
                alertaErro.setTitle("​Erro na Exclusão");
                alertaErro.setHeaderText("Não foi possível excluir o estoque");
                alertaErro.setContentText("Erro: " + e.getMessage());
                alertaErro.showAndWait();
                e.printStackTrace();
            }
        } else {
            // Usuário cancelou a exclusão
            System.out.println("Exclusão cancelada pelo usuário.");
        }
    }
}