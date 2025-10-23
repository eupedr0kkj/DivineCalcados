package crud_colmeia;

import java.util.List;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import model.Colmeia;

public class DashboardController {

    // KPIs Principais
    @FXML private Label labelTotalCadastrados;
    @FXML private Label labelEstoque;
    @FXML private Label labelLancamentos;
    @FXML private Label labelTeste;
    
    // Novos KPIs
    @FXML private Label labelEstoqueMinimo;
    @FXML private Label labelEstoqueMaximo;
    @FXML private Label labelVariacaoMes;
    @FXML private Label labelProdutoMaisEstocado;
    
    // Progress Bars
    @FXML private ProgressBar progressEstoque;
    @FXML private ProgressBar progressValor;
    
    // Gráficos
    @FXML private PieChart pieChartTipos;
    @FXML private PieChart pieChartMateriais;
    @FXML private BarChart<String, Number> barChartMensal;

    @FXML
    public void initialize() {
        carregarDadosDashboard();
    }

    private void carregarDadosDashboard() {
        carregarKPIsPrincipais();
        carregarKPIsSecundarios();
        carregarGraficos();
    }

    private void carregarKPIsPrincipais() {
        try {
            // Total de calçados cadastrados
            Long totalCadastrados = new DAO<>(Colmeia.class).contarTodos();
            labelTotalCadastrados.setText(totalCadastrados + " modelos");
            
        } catch (Exception e) {
            labelTotalCadastrados.setText("Erro");
        }

        try {
            // Total em estoque
            String jpqlEstoque = "select coalesce(sum(c.numeroQuadros), 0) from Colmeia c";
            Long totalEstoque = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpqlEstoque, Long.class)
                    .getSingleResult();
            labelEstoque.setText(totalEstoque + " caixas");
            
        } catch (Exception e) {
            labelEstoque.setText("Erro");
        }

        try {
            // Valor unitário médio
            String jpqlValorUnitario = "select coalesce(avg(c.valorUnitario), 0) from Colmeia c where c.valorUnitario > 0";
            Double valorUnitario = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpqlValorUnitario, Double.class)
                    .getSingleResult();
            labelLancamentos.setText(String.format("R$ %.2f", valorUnitario));
            
        } catch (Exception e) {
            labelLancamentos.setText("Erro");
        }

        try {
            // Valor total do estoque
            String jpqlValorTotal = "select coalesce(sum(c.numeroQuadros * c.valorUnitario), 0) from Colmeia c where c.valorUnitario > 0";
            Double valorTotal = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpqlValorTotal, Double.class)
                    .getSingleResult();
            labelTeste.setText(String.format("R$ %.2f", valorTotal));
            
        } catch (Exception e) {
            labelTeste.setText("Erro");
        }
    }

    private void carregarKPIsSecundarios() {
        try {
            // Estoque mínimo e máximo
            String jpqlMinMax = "select min(c.numeroQuadros), max(c.numeroQuadros) from Colmeia c";
            Object[] minMax = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpqlMinMax, Object[].class)
                    .getSingleResult();
            
            Integer estoqueMin = minMax[0] != null ? ((Number) minMax[0]).intValue() : 0;
            Integer estoqueMax = minMax[1] != null ? ((Number) minMax[1]).intValue() : 0;
            
            labelEstoqueMinimo.setText(String.valueOf(estoqueMin));
            labelEstoqueMaximo.setText(String.valueOf(estoqueMax));
            
        } catch (Exception e) {
            labelEstoqueMinimo.setText("Erro");
            labelEstoqueMaximo.setText("Erro");
        }

        try {
            // Variação do mês
            labelVariacaoMes.setText("0%");
            
        } catch (Exception e) {
            labelVariacaoMes.setText("Erro");
        }

        try {
            // Produto mais estocado
            String jpqlMaisEstocado = "select c.identificacao from Colmeia c order by c.numeroQuadros desc";
            List<String> resultados = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpqlMaisEstocado, String.class)
                    .setMaxResults(1)
                    .getResultList();
            
            if (!resultados.isEmpty()) {
                labelProdutoMaisEstocado.setText(resultados.get(0));
            }
            
        } catch (Exception e) {
            labelProdutoMaisEstocado.setText("Erro");
        }
    }

    private void carregarGraficos() {
        carregarPieChartTipos();
        carregarPieChartMateriais();
    }

    private void carregarPieChartTipos() {
        try {
            String jpql = "select c.tipo, count(c) from Colmeia c group by c.tipo";
            List<Object[]> resultados = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpql, Object[].class)
                    .getResultList();
            
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            
            for (Object[] resultado : resultados) {
                String tipo = (String) resultado[0];
                Long count = (Long) resultado[1];
                pieChartData.add(new PieChart.Data(tipo + " (" + count + ")", count));
            }
            
            pieChartTipos.setData(pieChartData);
            
        } catch (Exception e) {
            System.out.println("Erro ao carregar pie chart tipos: " + e.getMessage());
        }
    }

    private void carregarPieChartMateriais() {
        try {
            String jpql = "select c.status, count(c) from Colmeia c group by c.status";
            List<Object[]> resultados = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpql, Object[].class)
                    .getResultList();
            
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            
            for (Object[] resultado : resultados) {
                String material = (String) resultado[0];
                Long count = (Long) resultado[1];
                pieChartData.add(new PieChart.Data(material + " (" + count + ")", count));
            }
            
            pieChartMateriais.setData(pieChartData);
            
        } catch (Exception e) {
            System.out.println("Erro ao carregar pie chart materiais: " + e.getMessage());
        }
    }

    @FXML
    public void atualizarDados() {
        carregarDadosDashboard();
    }

    @FXML
    public void atualizarDashboard() {
        carregarDadosDashboard();
    }
}