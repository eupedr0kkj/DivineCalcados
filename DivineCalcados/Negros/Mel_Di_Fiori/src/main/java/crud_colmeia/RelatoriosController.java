package crud_colmeia;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Colmeia;

public class RelatoriosController {

    @FXML
    private ComboBox<String> comboPeriodo;

    @FXML
    private Label labelTotalRegistros;

    @FXML
    private Label labelPeriodoSelecionado;

    @FXML
    private TableView<Colmeia> tableRelatorios;

    @FXML
    private TableColumn<Colmeia, Long> colId;

    @FXML
    private TableColumn<Colmeia, String> colIdentificacao;

    @FXML
    private TableColumn<Colmeia, String> colLocalizacao;

    @FXML
    private TableColumn<Colmeia, String> colTipo;

    @FXML
    private TableColumn<Colmeia, String> colStatus;

    @FXML
    private TableColumn<Colmeia, String> colData;

    @FXML
    private TableColumn<Colmeia, Integer> colQuadros;

    @FXML
    private TableColumn<Colmeia, Double> colValor;

    @FXML
    private VBox boxEstatisticas;

    @FXML
    private Label labelTotalEstoque;

    @FXML
    private Label labelValorTotal;

    @FXML
    private Label labelMediaValor;

    private ObservableList<Colmeia> dados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configura o ComboBox de períodos
        comboPeriodo.getItems().addAll(
            "Todos os Registros",
            "Hoje",
            "Esta Semana", 
            "Este Mês",
            "Últimos 7 dias",
            "Últimos 30 dias"
        );
        comboPeriodo.setValue("Todos os Registros");

        // Configura as colunas da tabela
        configurarTabela();

        // Carrega TODOS os dados inicialmente
        carregarTodosRegistros();

        // Listener para mudanças no ComboBox
        comboPeriodo.valueProperty().addListener((obs, oldVal, newVal) -> {
            carregarRelatorioPorPeriodo(newVal);
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colIdentificacao.setCellValueFactory(new PropertyValueFactory<>("identificacao"));
        colLocalizacao.setCellValueFactory(new PropertyValueFactory<>("localizacao"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colData.setCellValueFactory(cellData -> {
            LocalDate data = cellData.getValue().getDataInstalacao();
            String dataFormatada = data != null ? 
                data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "N/A";
            return new javafx.beans.property.SimpleStringProperty(dataFormatada);
        });
        colQuadros.setCellValueFactory(new PropertyValueFactory<>("numeroQuadros"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valorUnitario"));

        tableRelatorios.setItems(dados);
    }

    private void carregarRelatorioPorPeriodo(String periodo) {
        switch (periodo) {
            case "Todos os Registros":
                carregarTodosRegistros();
                break;
            case "Hoje":
                carregarRelatorioHoje();
                break;
            case "Esta Semana":
                carregarRelatorioEstaSemana();
                break;
            case "Este Mês":
                carregarRelatorioEsteMes();
                break;
            case "Últimos 7 dias":
                carregarRelatorioUltimos7Dias();
                break;
            case "Últimos 30 dias":
                carregarRelatorioUltimos30Dias();
                break;
        }
    }

    private void carregarTodosRegistros() {
        String jpql = "SELECT c FROM Colmeia c ORDER BY c.dataInstalacao DESC";
        
        List<Colmeia> resultados = new DAO<>(Colmeia.class).getEntityManager()
                .createQuery(jpql, Colmeia.class)
                .getResultList();
        
        atualizarTabelaEstatisticas(resultados, "Todos os Registros");
    }

    private void carregarRelatorioHoje() {
        LocalDate hoje = LocalDate.now();
        String jpql = "SELECT c FROM Colmeia c WHERE c.dataInstalacao = :hoje ORDER BY c.dataInstalacao DESC";
        
        List<Colmeia> resultados = new DAO<>(Colmeia.class).getEntityManager()
                .createQuery(jpql, Colmeia.class)
                .setParameter("hoje", hoje)
                .getResultList();
        
        atualizarTabelaEstatisticas(resultados, "Hoje (" + hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
    }

    private void carregarRelatorioEstaSemana() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioSemana = hoje.minusDays(hoje.getDayOfWeek().getValue() - 1);
        
        String jpql = "SELECT c FROM Colmeia c WHERE c.dataInstalacao BETWEEN :inicio AND :fim ORDER BY c.dataInstalacao DESC";
        
        List<Colmeia> resultados = new DAO<>(Colmeia.class).getEntityManager()
                .createQuery(jpql, Colmeia.class)
                .setParameter("inicio", inicioSemana)
                .setParameter("fim", hoje)
                .getResultList();
        
        atualizarTabelaEstatisticas(resultados, "Esta Semana (" + inicioSemana.format(DateTimeFormatter.ofPattern("dd/MM")) + " a " + hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
    }

    private void carregarRelatorioEsteMes() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioMes = LocalDate.of(hoje.getYear(), hoje.getMonth(), 1);
        
        String jpql = "SELECT c FROM Colmeia c WHERE c.dataInstalacao BETWEEN :inicio AND :fim ORDER BY c.dataInstalacao DESC";
        
        List<Colmeia> resultados = new DAO<>(Colmeia.class).getEntityManager()
                .createQuery(jpql, Colmeia.class)
                .setParameter("inicio", inicioMes)
                .setParameter("fim", hoje)
                .getResultList();
        
        atualizarTabelaEstatisticas(resultados, "Este Mês (" + hoje.getMonth().toString() + " " + hoje.getYear() + ")");
    }

    private void carregarRelatorioUltimos7Dias() {
        LocalDate hoje = LocalDate.now();
        LocalDate seteDiasAtras = hoje.minusDays(6);
        
        String jpql = "SELECT c FROM Colmeia c WHERE c.dataInstalacao BETWEEN :inicio AND :fim ORDER BY c.dataInstalacao DESC";
        
        List<Colmeia> resultados = new DAO<>(Colmeia.class).getEntityManager()
                .createQuery(jpql, Colmeia.class)
                .setParameter("inicio", seteDiasAtras)
                .setParameter("fim", hoje)
                .getResultList();
        
        atualizarTabelaEstatisticas(resultados, "Últimos 7 dias (" + seteDiasAtras.format(DateTimeFormatter.ofPattern("dd/MM")) + " a " + hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
    }

    private void carregarRelatorioUltimos30Dias() {
        LocalDate hoje = LocalDate.now();
        LocalDate trintaDiasAtras = hoje.minusDays(29);
        
        String jpql = "SELECT c FROM Colmeia c WHERE c.dataInstalacao BETWEEN :inicio AND :fim ORDER BY c.dataInstalacao DESC";
        
        List<Colmeia> resultados = new DAO<>(Colmeia.class).getEntityManager()
                .createQuery(jpql, Colmeia.class)
                .setParameter("inicio", trintaDiasAtras)
                .setParameter("fim", hoje)
                .getResultList();
        
        atualizarTabelaEstatisticas(resultados, "Últimos 30 dias (" + trintaDiasAtras.format(DateTimeFormatter.ofPattern("dd/MM")) + " a " + hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
    }

    private void atualizarTabelaEstatisticas(List<Colmeia> resultados, String periodo) {
        dados.setAll(resultados);
        
        // Atualiza labels
        labelTotalRegistros.setText(String.valueOf(resultados.size()));
        labelPeriodoSelecionado.setText(periodo);
        
        // Calcula estatísticas
        int totalEstoque = resultados.stream().mapToInt(Colmeia::getNumeroQuadros).sum();
        double valorTotal = resultados.stream()
                .filter(c -> c.getValorUnitario() != null)
                .mapToDouble(c -> c.getNumeroQuadros() * c.getValorUnitario())
                .sum();
        
        double mediaValor = resultados.stream()
                .filter(c -> c.getValorUnitario() != null && c.getValorUnitario() > 0)
                .mapToDouble(Colmeia::getValorUnitario)
                .average()
                .orElse(0.0);
        
        labelTotalEstoque.setText(String.valueOf(totalEstoque));
        labelValorTotal.setText(String.format("R$ %.2f", valorTotal));
        labelMediaValor.setText(String.format("R$ %.2f", mediaValor));
    }
}