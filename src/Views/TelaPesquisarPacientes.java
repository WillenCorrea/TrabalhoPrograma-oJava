package Views;

import Entities.PacienteEntity;
import Services.SistemaService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.*;
import Utils.*;

import java.io.ByteArrayInputStream;
import java.util.List;

public class TelaPesquisarPacientes {

    private final SistemaService sistemaService = new SistemaService();
    private Stage primaryStage;
    private VBox listaPacientesBox;
    private VBox painelDetalhes;
    private Label lblInfo;
    private ImageView fotoView;
    private Image imagemPadrao;

    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Pesquisar Pacientes");

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        // Campo de pesquisa
        TextField campoBusca = new TextField();
        campoBusca.setPromptText("Buscar por nome, CPF, cidade, etc...");

        // Lista dinâmica de pacientes
        listaPacientesBox = new VBox(5);
        ScrollPane scrollLista = new ScrollPane(listaPacientesBox);
        scrollLista.setFitToWidth(true);
        scrollLista.setPrefHeight(250);

        // Painel de detalhes
        lblInfo = new Label("Selecione um paciente para ver os detalhes.");
        lblInfo.setStyle("-fx-font-size: 13px;");
        lblInfo.setWrapText(true);

        imagemPadrao = new Image(getClass().getResourceAsStream("/assets/semfoto.png"));
        fotoView = new ImageView(imagemPadrao);
        fotoView.setFitHeight(150);
        fotoView.setFitWidth(150);
        fotoView.setPreserveRatio(true);

        painelDetalhes = new VBox(10, fotoView, lblInfo);
        painelDetalhes.setPadding(new Insets(15));
        painelDetalhes.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #ccc; -fx-border-radius: 5;");
        painelDetalhes.setAlignment(Pos.CENTER_LEFT);

        // Ação ao digitar
        campoBusca.textProperty().addListener((obs, oldVal, newVal) -> atualizarLista(newVal));

        // Layout final
        root.getChildren().addAll(campoBusca, scrollLista, painelDetalhes);
        atualizarLista("");

        Scene scene = new Scene(root, 550, 500);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        JanelaUtils.aplicarIcone(stage);
        stage.show();
    }

    private void atualizarLista(String filtro) {
        listaPacientesBox.getChildren().clear();
        List<PacienteEntity> pacientes = sistemaService.listarPacientesAlpha(); // Pega todos

        String termo = filtro.toLowerCase().trim();

        for (PacienteEntity paciente : pacientes) {
            String nome = paciente.getNome().toLowerCase();
            String cpf = paciente.getCpf().toLowerCase();
            String cidade = paciente.getCidade().toLowerCase();
            String uf = paciente.getEstado().toLowerCase();

            String status = getStatusDoPaciente(paciente.getCpf()).toLowerCase();
            int idade = calcularIdade(paciente.getDataNasc());
            String idadeTexto = String.valueOf(idade);

            boolean corresponde =
                    nome.contains(termo) ||
                    cpf.contains(termo) ||
                    cidade.contains(termo) ||
                    uf.contains(termo) ||
                    status.contains(termo) ||
                    idadeTexto.equals(termo) ||
                    termo.equals("idade " + idadeTexto) ||
                    termo.equals("status " + status);

            if (corresponde || termo.isEmpty()) {
                HBox linha = new HBox(30);
                linha.setPadding(new Insets(10));
                linha.setStyle("-fx-background-color: #eaeaea;");
                linha.setAlignment(Pos.CENTER_LEFT);

                Label lblNome = new Label(paciente.getNome());
                lblNome.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

                Label lblStatus = new Label(capitalizeStatus(status));
                lblStatus.setStyle("-fx-font-size: 14px;");

                Region espaco = new Region();
                HBox.setHgrow(espaco, Priority.ALWAYS);

                linha.getChildren().addAll(lblNome, espaco, lblStatus);
                linha.setOnMouseClicked(e -> mostrarDetalhes(paciente));
                listaPacientesBox.getChildren().add(linha);
            }
        }
    }

    private String getStatusDoPaciente(String cpf) {
        if (sistemaService.buscarObito(cpf) != null) {
            return "Falecido";
        } else if (sistemaService.buscarTeste(cpf) != null) {
            return sistemaService.buscarTeste(cpf).getResultado();
        } else {
            return "Não testado";
        }
    }

    private void mostrarDetalhes(PacienteEntity paciente) {
        // --- Informações do paciente ---
        String nome = paciente.getNome();
        String nascimentoBruto = paciente.getDataNasc();
        String nascimento = sistemaService.formatarData(nascimentoBruto);
        String cpfBruto = paciente.getCpf();
        String cpf = sistemaService.formatarCpf(cpfBruto);
        String cidade = paciente.getCidade();
        String uf = paciente.getEstado();

        String idadeTexto = calcularIdade(nascimentoBruto) + " anos";

        StringBuilder info = new StringBuilder();
        info.append("Nome: ").append(nome).append("\n");
        info.append("CPF: ").append(cpf).append("\n");
        info.append("Nascimento: ").append(nascimento).append(" (").append(idadeTexto).append(")\n");
        info.append("Endereço: ").append(cidade).append(" / ").append(uf).append("\n");

        var teste = sistemaService.buscarTeste(cpfBruto);
        var obito = sistemaService.buscarObito(cpfBruto);

        if (obito != null) {
            info.append("Status: Falecido (").append(sistemaService.formatarData(obito.getData())).append(")\n");
        } else if (teste != null) {
            info.append("Último Teste: ").append(teste.getResultado()).append(" em ").append(sistemaService.formatarData(teste.getData())).append("\n");
        } else {
            info.append("Status: Não testado\n");
        }

        // --- Layout horizontal com foto + dados ---
        fotoView.setFitHeight(150);
        fotoView.setFitWidth(150);
        fotoView.setPreserveRatio(true);

        if (paciente.getFoto() != null) {
            Image image = new Image(new ByteArrayInputStream(paciente.getFoto()));
            fotoView.setImage(image);
        } else {
            fotoView.setImage(imagemPadrao);
        }

        Label infoLabel = new Label(info.toString());
        infoLabel.setStyle("-fx-font-size: 13px;");
        infoLabel.setWrapText(true);
        infoLabel.setMaxWidth(300);


        HBox detalhesBox = new HBox(20, fotoView, infoLabel);
        detalhesBox.setAlignment(Pos.CENTER_LEFT);

        Button btnEditar = new Button("Alterar");
        btnEditar.setStyle("-fx-font-size: 12px;");
        btnEditar.setOnAction(e -> {
            TelaInserirPaciente telaEditar = new TelaInserirPaciente();
            Stage editarStage = telaEditar.startComPaciente(paciente);  // Agora temos acesso ao stage retornado
            editarStage.initOwner(primaryStage);
            editarStage.initModality(Modality.APPLICATION_MODAL);
            editarStage.setOnHiding(event -> {
                atualizarLista("");
                painelDetalhes.getChildren().setAll(fotoView, lblInfo); // volta ao estado inicial
                lblInfo.setText("Selecione um paciente para ver os detalhes.");
                fotoView.setImage(null);
            });
        });

        ImageView iconDeletar = new ImageView(new Image(getClass().getResourceAsStream("/assets/deletar.png")));
        iconDeletar.setFitHeight(16);
        iconDeletar.setFitWidth(16);
        Button btnDeletar = new Button("Deletar", iconDeletar);
        btnDeletar.setStyle("-fx-font-size: 12px; -fx-text-fill: red;");
        btnDeletar.setOnAction(e -> {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Confirmação");
            confirmacao.setHeaderText("Deseja realmente deletar o paciente?");
            confirmacao.setContentText("Essa ação não poderá ser desfeita.");

            confirmacao.showAndWait().ifPresent(resposta -> {
                if (resposta == ButtonType.OK) {
                    sistemaService.deletarPaciente(paciente.getCpf());
                    atualizarLista("");  // Atualiza a lista após remoção
                    painelDetalhes.getChildren().clear();  // Limpa os detalhes
                }
            });
        });

        HBox boxRodape = new HBox(10, btnEditar, btnDeletar);
        boxRodape.setAlignment(Pos.BOTTOM_RIGHT);
        boxRodape.setPadding(new Insets(10, 0, 0, 0));

        VBox conteudo = new VBox(10, detalhesBox, boxRodape);
        painelDetalhes.getChildren().setAll(conteudo);
    }

    private int calcularIdade(String dataNasc) {
        try {
            int dia = Integer.parseInt(dataNasc.substring(0, 2));
            int mes = Integer.parseInt(dataNasc.substring(2, 4));
            int ano = Integer.parseInt(dataNasc.substring(4, 8));

            java.time.LocalDate nascimento = java.time.LocalDate.of(ano, mes, dia);
            java.time.LocalDate hoje = java.time.LocalDate.now();

            return java.time.Period.between(nascimento, hoje).getYears();
        } catch (Exception e) {
            return 0;
        }
    }

    private String capitalizeStatus(String status) {
        if (status == null || status.isEmpty()) return status;
        return status.substring(0, 1).toUpperCase() + status.substring(1);
    }
}
