package Views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.image.*;
import javafx.stage.Modality;
import Entities.TesteEntity;
import Services.SistemaService;
import Utils.*;

import java.sql.Date;
import java.time.LocalDate;

public class TelaInserirTeste {

    public void start(Stage stage) {

        stage.setTitle("Inserir Teste");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_LEFT);

        // CPF do paciente
        Label lblCpf = new Label("CPF do paciente:");
        TextField txtCpf = new TextField();

        // Dados do paciente
        Label lblInfo = new Label();
        lblInfo.setStyle("-fx-font-size: 13px;");
        lblInfo.setWrapText(true);
        lblInfo.setMaxWidth(180);
        Image imagemPadrao = new Image(getClass().getResourceAsStream("/assets/semfoto.png"));
        ImageView fotoView = new ImageView(imagemPadrao);
        fotoView.setFitWidth(120);
        fotoView.setFitHeight(160);
        fotoView.setPreserveRatio(true);

        HBox infoPacienteBox = new HBox(10, fotoView, lblInfo);
        infoPacienteBox.setPadding(new Insets(10));
        infoPacienteBox.setAlignment(Pos.CENTER_LEFT);
        infoPacienteBox.setStyle("-fx-background-color:rgb(215, 215, 215); -fx-border-color: #ccc; -fx-border-radius: 5; -fx-background-radius: 5;");

        // Resultado
        Label lblResultado = new Label("Resultado do Teste:");
        ComboBox<String> resultadoCombo = new ComboBox<>();
        resultadoCombo.getItems().addAll("Positivo", "Negativo");

        // Data do teste
        Label dataLabel = new Label("Data do Teste:");
        TextField diaField = new TextField();
        diaField.setPromptText("DD");
        diaField.setPrefWidth(50);

        TextField mesField = new TextField();
        mesField.setPromptText("MM");
        mesField.setPrefWidth(50);

        TextField anoField = new TextField();
        anoField.setPromptText("YY");
        anoField.setPrefWidth(50);

        HBox dataBox = new HBox(5, dataLabel, diaField, new Label("/"), mesField, new Label("/"), anoField);

        ImageView iconSalvar = new ImageView(new Image(getClass().getResourceAsStream("/assets/salvar.png")));
        iconSalvar.setFitHeight(16);
        iconSalvar.setFitWidth(16);
        Button btnSalvar = new Button("Salvar", iconSalvar);
        Button btnCancelar = new Button("Cancelar");
        HBox botoesBox = new HBox(10, btnSalvar, btnCancelar);
        botoesBox.setAlignment(Pos.BOTTOM_RIGHT);
        botoesBox.setPadding(new Insets(10, 0, 0, 0));

        btnSalvar.setOnAction(e -> {
            String cpf = txtCpf.getText().trim();
            String resultado = resultadoCombo.getValue();
            String dia = diaField.getText().trim();
            String mes = mesField.getText().trim();
            String ano = anoField.getText().trim();

            if (dia.length() == 1) dia = "0" + dia;
            if (mes.length() == 1) mes = "0" + mes;

            if (cpf.isEmpty() || resultado.isEmpty() || dia.isEmpty() || mes.isEmpty() || ano.isEmpty()) {
                showError("Preencha todos os campos.");
                return;
            }

            if (!dia.matches("\\d{2}") || !mes.matches("\\d{2}") || !ano.matches("\\d{4}")) {
                showError("Dia e mês devem conter 2 dígitos, e o ano deve conter 4 dígitos numéricos.");
                return;
            }

            SistemaService service = new SistemaService();
            if (service.buscarPaciente(cpf) == null) {
                showError("Paciente com este CPF não está cadastrado.");
                return;
            }

            LocalDate dataTeste;
            try {
                int d = Integer.parseInt(dia);
                int m = Integer.parseInt(mes);
                int a = Integer.parseInt(ano);
                int anoCompleto = (a <= 25) ? 2000 + a : 1900 + a;
                dataTeste = LocalDate.of(anoCompleto, m, d);
            } catch (Exception ex) {
                showError("Data inválida");
                return;
            }

            try {
                int d = Integer.parseInt(dia);
                int m = Integer.parseInt(mes);
                int a = Integer.parseInt(ano);
                LocalDate nascimento = LocalDate.of(a, m, d);
                if (nascimento.isAfter(LocalDate.now())) {
                    showError("A data de teste não pode estar no futuro.");
                    return;
                }
            } catch (Exception ex) {
                showError("Verifique se a data está correta.");
                return;
            }

            try {
                String dataTest = dia + mes + ano;
                TesteEntity teste = new TesteEntity();
                teste.setCpfPaciente(cpf);
                teste.setResultado(resultado);
                teste.setData(dataTest);

                service.registrarTeste(teste);

                Alert alerta = new Alert(Alert.AlertType.INFORMATION);
                alerta.setTitle("Teste Cadastrado");
                alerta.setHeaderText(null);
                alerta.setContentText("Teste cadastrado com sucesso.");
                alerta.showAndWait();

                stage.close();
            } catch (Exception ex) {
                showError("Erro ao salvar o teste: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        txtCpf.setOnKeyReleased(e -> {
            String cpfDigitado = txtCpf.getText().trim();
            if (cpfDigitado.length() == 11 && cpfDigitado.matches("\\d+")) {
                SistemaService service = new SistemaService();
                var paciente = service.buscarPaciente(cpfDigitado);

                if (paciente != null) {
                    lblInfo.setText(
                        "Nome: " + paciente.getNome() + "\n" +
                        "Nascimento: " + service.formatarData(paciente.getDataNasc()) + "\n" +
                        "Endereço: " + paciente.getCidade() + " / " + paciente.getEstado()
                    );

                    if (paciente.getFoto() != null) {
                        javafx.scene.image.Image img = new javafx.scene.image.Image(
                            new java.io.ByteArrayInputStream(paciente.getFoto())
                        );
                        fotoView.setImage(img);
                    } else {
                        fotoView.setImage(imagemPadrao);
                    }
                } else {
                    lblInfo.setText("Paciente não encontrado.");
                    fotoView.setImage(imagemPadrao);
                }
            } else {
                lblInfo.setText("");
                fotoView.setImage(imagemPadrao);
            }
        });

        btnCancelar.setOnAction(e -> stage.close());

        layout.getChildren().addAll(lblCpf, txtCpf, infoPacienteBox, lblResultado, resultadoCombo, dataBox, botoesBox);

        Scene scene = new Scene(layout, 350, 450);
        stage.setScene(scene);
        stage.setResizable(false);
        JanelaUtils.aplicarIcone(stage);
        stage.show();
    }

    private void showError(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Erro");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
