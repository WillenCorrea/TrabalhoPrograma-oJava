package Views;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.Node;
import javafx.util.Duration;
import javafx.application.Platform;
import javafx.stage.*;
import java.util.*;
import javafx.scene.image.*;
import java.io.*;
import Services.SistemaService;
import Utils.*;

public class TelaPrincipal {

    private PieChart graficoPizza;
    private final SistemaService sistemaService = new SistemaService();

    private List<String> mensagensRotativas;
    private int mensagemIndex = 0;

    public void start(Stage stage) {

        BorderPane layoutPrincipal = new BorderPane();

        // --- TOOLBAR (TOPO) ---
        ImageView iconInserir = new ImageView(new Image(getClass().getResourceAsStream("/assets/inserir.png")));
        iconInserir.setFitHeight(16);
        iconInserir.setFitWidth(16);
        MenuButton menuInserir = new MenuButton("Inserir", iconInserir);
            MenuItem itemPaciente = new MenuItem("Paciente");
            itemPaciente.setOnAction(e -> {
                TelaInserirPaciente tela = new TelaInserirPaciente();
                Stage inserirPaciente = new Stage();
                inserirPaciente.initOwner(stage);
                inserirPaciente.initModality(Modality.APPLICATION_MODAL);
                tela.start(inserirPaciente);
                inserirPaciente.setOnHiding(ev -> atualizarGrafico());
            });
            MenuItem itemTeste = new MenuItem("Teste");
            itemTeste.setOnAction(e -> {
                TelaInserirTeste tela = new TelaInserirTeste();
                Stage inserirTeste = new Stage();
                inserirTeste.initOwner(stage);
                inserirTeste.initModality(Modality.APPLICATION_MODAL);
                tela.start(inserirTeste);
                inserirTeste.setOnHiding(ev -> atualizarGrafico());
            });
            MenuItem itemObito = new MenuItem("Óbito");
            itemObito.setOnAction(e -> {
                TelaInserirObito tela = new TelaInserirObito();
                Stage inserirObito = new Stage();
                inserirObito.initOwner(stage);
                inserirObito.initModality(Modality.APPLICATION_MODAL);
                tela.start(inserirObito);
                inserirObito.setOnHiding(ev -> atualizarGrafico());
            });
        menuInserir.getItems().addAll(itemPaciente, itemTeste, itemObito);

        //Submenu Importar
        ImageView iconImportar = new ImageView(new Image(getClass().getResourceAsStream("/assets/importar.png")));
        iconImportar.setFitHeight(16);
        iconImportar.setFitWidth(16);
        MenuButton menuImportar = new MenuButton("Importar", iconImportar);
            // Submenu Pacientes
            Menu menuImportarPacientes = new Menu("Pacientes");
                // Importar Txt
                MenuItem importarPacientesTxt = new MenuItem("Importar de TXT");
                importarPacientesTxt.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Selecionar arquivo TXT de Pacientes");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos TXT", "*.txt"));
                    File file = fileChooser.showOpenDialog(stage);
                    if (file != null) {
                        sistemaService.importarPacientesDeTxt(file.getAbsolutePath());
                        atualizarGrafico();
                    }
                });
                // Importar Bin
                MenuItem importarPacientesBin = new MenuItem("Importar de BIN");
                importarPacientesBin.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Selecionar arquivo BIN de Pacientes");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos Binários", "*.bin"));
                    File file = fileChooser.showOpenDialog(stage);
                    if (file != null) {
                        sistemaService.importarTudoDeBinario(file.getAbsolutePath());
                        atualizarGrafico();
                    }
                });
                menuImportarPacientes.getItems().addAll(importarPacientesTxt, importarPacientesBin);

            // Submenu Testes
            Menu menuImportarTestes = new Menu("Testes");
                MenuItem importarTestesTxt = new MenuItem("Importar de TXT");
                importarTestesTxt.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Selecionar arquivo TXT de Testes");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos TXT", "*.txt"));
                    File file = fileChooser.showOpenDialog(stage);
                    if (file != null) {
                        sistemaService.importarTestesDeTxt(file.getAbsolutePath());
                        atualizarGrafico();
                    }
                });
                menuImportarTestes.getItems().add(importarTestesTxt);

            // Submenu Óbitos
            Menu menuImportarObitos = new Menu("Óbitos");
                MenuItem importarObitosTxt = new MenuItem("Importar de TXT");
                importarObitosTxt.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Selecionar arquivo TXT de Óbitos");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos TXT", "*.txt"));
                    File file = fileChooser.showOpenDialog(stage);
                    if (file != null) {
                        sistemaService.importarObitosDeTxt(file.getAbsolutePath());
                        atualizarGrafico();
                    }
                });
                menuImportarObitos.getItems().add(importarObitosTxt);
            menuImportar.getItems().addAll(menuImportarPacientes, menuImportarTestes, menuImportarObitos);
        //Submenu Exportar
        ImageView iconExportar = new ImageView(new Image(getClass().getResourceAsStream("/assets/exportar.png")));
        iconExportar.setFitHeight(16);
        iconExportar.setFitWidth(16);
        MenuButton menuExportar = new MenuButton("Exportar", iconExportar);
            // Submenu Pacientes
            Menu menuPacientes = new Menu("Pacientes");
                // Exportar Pacientes TXT
                MenuItem exportarPacientesTxt = new MenuItem("Exportar como TXT");
                exportarPacientesTxt.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Salvar Pacientes como TXT");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo de Texto", "*.txt"));
                    File file = fileChooser.showSaveDialog(stage);
                    if (file != null) {
                        sistemaService.exportarPacientesParaTxt(file.getAbsolutePath());
                    }
                });
                // Exportar Pacientes BIN
                MenuItem exportarPacientesBin = new MenuItem("Exportar como BIN");
                exportarPacientesBin.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Salvar Pacientes como BIN");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo Binário", "*.bin"));
                    File file = fileChooser.showSaveDialog(stage);
                    if (file != null) {
                        sistemaService.exportarBinario(file.getAbsolutePath());
                    }
                });
            // Submenu Testes
            Menu menuTestes = new Menu("Testes");
                // Exportar Testes TXT
                MenuItem exportarTestesTxt = new MenuItem("Exportar como TXT");
                exportarTestesTxt.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Salvar Testes como TXT");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo de Texto", "*.txt"));
                    File file = fileChooser.showSaveDialog(stage);
                    if (file != null) {
                        sistemaService.exportarTestesParaTxt(file.getAbsolutePath());
                    }
                });
            // Submenu Óbitos
            Menu menuObitos = new Menu("Óbitos");
                // Exportar Óbitos TXT
                MenuItem exportarObitosTxt = new MenuItem("Exportar como TXT");
                exportarObitosTxt.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Salvar Óbitos como TXT");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo de Texto", "*.txt"));
                    File file = fileChooser.showSaveDialog(stage);
                    if (file != null) {
                        sistemaService.exportarObitosParaTxt(file.getAbsolutePath());
                    }
                });
            // Submenu Estatisticas Mensais
            Menu menuEstatisticas = new Menu("Estatísticas Mensais");
                // Exportar Dados CSV
                MenuItem exportarDadosMensais = new MenuItem("Exportar como CSV");
                exportarDadosMensais.setOnAction(e -> {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Salvar Dados como CSV");
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV","*.csv"));
                    File file = fileChooser.showSaveDialog(stage);
                    if (file != null) {
                        sistemaService.exportarCsvEstatisticasMensais(file.getAbsolutePath());
                    }
                });
            // Adiciona itens aos menus
            menuPacientes.getItems().addAll(exportarPacientesTxt, exportarPacientesBin);
            menuTestes.getItems().add(exportarTestesTxt);
            menuObitos.getItems().add(exportarObitosTxt);
            menuEstatisticas.getItems().add(exportarDadosMensais);
            // Adiciona ao menu Exportar
            menuExportar.getItems().addAll(menuPacientes, menuTestes, menuObitos, menuEstatisticas);

        //Botao sobre
        Button btnSobre = new Button("Sobre");
        btnSobre.setOnAction(e -> mostrarJanelaSobre());

        // Adiciona a ToolsBar
        ToolBar toolBar = new ToolBar(
                menuInserir,
                menuImportar,
                menuExportar,
                btnSobre
        );
        layoutPrincipal.setTop(toolBar);

        // --- MENU LATERAL (DIREITA) ---
        VBox menuLateral = new VBox(20);
        menuLateral.setPadding(new Insets(30));
        menuLateral.setAlignment(Pos.CENTER);
        menuLateral.setStyle("-fx-background-color:rgb(196, 196, 196);");

        ImageView iconMenu = new ImageView(new Image(getClass().getResourceAsStream("/assets/menu.png")));

        Label tituloMenu = new Label("Sistema de Pacientes");
        tituloMenu.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
        tituloMenu.setAlignment(Pos.CENTER);
        tituloMenu.setMaxWidth(Double.MAX_VALUE);
        menuLateral.setPadding(new Insets(10, 30, 30, 30));

        Button btnInserirPaciente = criarBotaoMenu("Inserir Paciente");
        btnInserirPaciente.setOnAction(e -> {
            TelaInserirPaciente tela = new TelaInserirPaciente();
            Stage inserirPaciente = new Stage();
            inserirPaciente.initOwner(stage); 
            inserirPaciente.initModality(Modality.APPLICATION_MODAL); 
            tela.start(inserirPaciente);

            inserirPaciente.setOnHiding(event -> atualizarGrafico());
        });

        Button btnPesquisarPacientes = criarBotaoMenu("Pesquisar Pacientes");
        btnPesquisarPacientes.setOnAction(e -> {
            TelaPesquisarPacientes tela = new TelaPesquisarPacientes();
            Stage pesquisarStage = new Stage();
            pesquisarStage.initOwner(stage);
            pesquisarStage.initModality(Modality.APPLICATION_MODAL);
            tela.start(pesquisarStage);

            pesquisarStage.setOnHiding(event -> atualizarGrafico());
        });

        Button btnInserirTeste = criarBotaoMenu("Inserir Teste");
        btnInserirTeste.setOnAction(e -> {
            TelaInserirTeste tela = new TelaInserirTeste();
            Stage inserirTeste = new Stage();
            inserirTeste.initOwner(stage);
            inserirTeste.initModality(Modality.APPLICATION_MODAL);
            tela.start(inserirTeste);

            inserirTeste.setOnHiding(event -> atualizarGrafico());
        });

        Button btnInserirObito = criarBotaoMenu("Inserir Óbito");
        btnInserirObito.setOnAction(e -> {
            TelaInserirObito tela = new TelaInserirObito();
            Stage inserirObito = new Stage();
            inserirObito.initOwner(stage);
            inserirObito.initModality(Modality.APPLICATION_MODAL);
            tela.start(inserirObito);

            inserirObito.setOnHiding(event -> atualizarGrafico());
        });

        menuLateral.getChildren().addAll(iconMenu, tituloMenu);
        menuLateral.getChildren().addAll(
                btnInserirPaciente,
                btnPesquisarPacientes,
                btnInserirTeste,
                btnInserirObito
        );

        layoutPrincipal.setRight(menuLateral);

        // --- GRÁFICO DE PIZZA (ESQUERDA) ---
        Map<String, Integer> stats = sistemaService.obterEstatisticas();

        graficoPizza = new PieChart();
        graficoPizza.setTitle("Estatísticas de Pacientes");

        List<PieChart.Data> dados = List.of(
            new PieChart.Data("Não Testados (" + stats.get("Não Testados") + ")", stats.get("Não Testados")),
            new PieChart.Data("Negativos (" + stats.get("Negativos") + ")", stats.get("Negativos")),
            new PieChart.Data("Positivos (" + stats.get("Positivos") + ")", stats.get("Positivos")),
            new PieChart.Data("Óbitos (" + stats.get("Óbitos") + ")", stats.get("Óbitos"))
        );

        graficoPizza.getData().addAll(dados);

        // --- TEXTO ROTATIVO (ABAIXO DO GRÁFICO) ---
        gerarMensagensRotativas();
        Label textoRotativo = new Label(mensagensRotativas.get(0));
        textoRotativo.setStyle("-fx-font-size: 14px; -fx-padding: 10px;");
        textoRotativo.setWrapText(true);

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(15), event -> {
            mensagemIndex = (mensagemIndex + 1) % mensagensRotativas.size();
            textoRotativo.setText(mensagensRotativas.get(mensagemIndex));
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        VBox esquerda = new VBox(20, graficoPizza, textoRotativo);
        esquerda.setPadding(new Insets(20));
        esquerda.setAlignment(Pos.TOP_CENTER);

        HBox.setHgrow(esquerda, Priority.ALWAYS);
        VBox.setVgrow(graficoPizza, Priority.ALWAYS);
        graficoPizza.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        layoutPrincipal.setLeft(esquerda);

        // --- CENA ---
        Scene cena = new Scene(layoutPrincipal, 800,600);
        stage.setTitle("Sistema de Pacientes");
        JanelaUtils.aplicarIcone(stage);
        stage.setScene(cena);
        stage.setResizable(false);
        stage.show();
    }

    private Button criarBotaoMenu(String texto) {
        Button botao = new Button(texto);
        botao.setPrefWidth(200);
        botao.setPrefHeight(50);
        botao.setStyle("-fx-font-size: 16px;");
        return botao;
    }

    private void atualizarGrafico() {
        graficoPizza.getData().clear();
        var stats = sistemaService.obterEstatisticas();

        List<PieChart.Data> dados = List.of(
            new PieChart.Data("Não Testados (" + stats.get("Não Testados") + ")", stats.get("Não Testados")),
            new PieChart.Data("Negativos (" + stats.get("Negativos") + ")", stats.get("Negativos")),
            new PieChart.Data("Positivos (" + stats.get("Positivos") + ")", stats.get("Positivos")),
            new PieChart.Data("Óbitos (" + stats.get("Óbitos") + ")", stats.get("Óbitos"))
        );

        graficoPizza.getData().addAll(dados);
    }

    private void mostrarJanelaSobre() {
        Stage sobreStage = new Stage();
        sobreStage.initModality(Modality.APPLICATION_MODAL);
        sobreStage.setTitle("Sobre");

        Label titulo = new Label("Sistema de Gestão de Pacientes");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label texto = new Label(
            "Versão: 1.0\n" +
            "Desenvolvido por: Willen Corrêa\n" +
            "Tecnologias: JavaFX, SQLite\n\n" +
            "Este sistema permite o gerenciamento de pacientes, testes e óbitos,\n" +
            "com funcionalidades de importação/exportação e análise estatística."
        );
        texto.setStyle("-fx-font-size: 14px;");
        texto.setWrapText(true);

        VBox conteudo = new VBox(10, titulo, texto);
        conteudo.setAlignment(Pos.CENTER_LEFT);
        conteudo.setPadding(new Insets(20));

        Button btnFechar = new Button("Fechar");
        btnFechar.setPrefWidth(100);
        btnFechar.setOnAction(e -> sobreStage.close());

        VBox layout = new VBox(20, conteudo, btnFechar);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(10));

        Scene cena = new Scene(layout, 500, 300);
        sobreStage.setScene(cena);
        sobreStage.setResizable(false);
        sobreStage.centerOnScreen();

        // Ícone, se quiser manter consistência visual
        JanelaUtils.aplicarIcone(sobreStage);

        sobreStage.showAndWait();
    }
    
    private void gerarMensagensRotativas() {
        Map<String, Integer> stats = sistemaService.obterEstatisticas();
        int total = stats.values().stream().mapToInt(Integer::intValue).sum();

        mensagensRotativas = List.of(
            "Total de pacientes cadastrados: " + total,
            "Pacientes ainda não testados: " + stats.get("Não Testados"),
            "Casos negativos registrados: " + stats.get("Negativos"),
            "Casos positivos identificados: " + stats.get("Positivos"),
            "Óbitos confirmados: " + stats.get("Óbitos"),
            "Taxa de testagem: " + calcularTaxa(stats, total) + "%",
            "Taxa de infecção: " + calcularTaxa(stats.get("Positivos"), total) + "%",
            "Taxa de mortalidade entre positivos: " + calcularTaxa(stats.get("Óbitos"), stats.get("Positivos")) + "%",
            "Última atualização em tempo real.",
            "Mantenha os dados dos pacientes sempre atualizados."
        );
    }

    private String calcularTaxa(int parte, int total) {
        if (total == 0) return "0.0";
        double taxa = (parte * 100.0) / total;
        return String.format("%.1f", taxa);
    }

    private String calcularTaxa(Map<String, Integer> stats, int total) {
        int testados = stats.get("Negativos") + stats.get("Positivos");
        return calcularTaxa(testados, total);
    }
}
