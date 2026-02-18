package Views;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import Entities.PacienteEntity;
import Services.SistemaService;
import Utils.*;

import java.io.File;
import java.nio.file.Files;
import java.sql.Date;
import java.time.LocalDate;


public class TelaInserirPaciente {

    public void start(Stage stage) {
        stage.setTitle("Inserir Paciente");

        // --- Espaço para a foto ---
        VBox fotoBox = new VBox();
        fotoBox.setPrefSize(90, 120);
        fotoBox.setStyle("-fx-border-color: black; -fx-border-width: 2;");
        fotoBox.setAlignment(Pos.CENTER);

        Image imagemPadrao = new Image(getClass().getResourceAsStream("/assets/semfoto.png"));
        ImageView fotoView = new ImageView(imagemPadrao);
        fotoView.setFitWidth(140);
        fotoView.setFitHeight(140);
        fotoView.setPreserveRatio(true);

        Label cliqueFotoLabel = new Label("Clique para adicionar foto");
        fotoBox.getChildren().addAll(fotoView, cliqueFotoLabel);

        // Armazena imagem como byte[]
        final byte[][] fotoBytes = new byte[1][];

        fotoBox.setOnMouseClicked(event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Selecionar Foto do Paciente");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File selectedFile = fileChooser.showOpenDialog(stage);
            if (selectedFile != null) {
                Image image = new Image(selectedFile.toURI().toString());
                fotoView.setImage(image);
                cliqueFotoLabel.setText("");

                try {
                    fotoBytes[0] = Files.readAllBytes(selectedFile.toPath());
                } catch (Exception ex) {
                    showError("Erro ao carregar imagem", "Não foi possível ler a imagem.");
                    ex.printStackTrace();
                }
            }
        });

        // --- Campos do formulário ---
        VBox camposBox = new VBox(15);
        camposBox.setPadding(new Insets(10));
        camposBox.setAlignment(Pos.TOP_LEFT);

        // Nome
        Label nomeLabel = new Label("Nome:");
        TextField nomeField = new TextField();
        HBox nomeBox = new HBox(80, nomeLabel, nomeField);

        // CPF
        Label cpfLabel = new Label("CPF:");
        TextField cpfField = new TextField();
        HBox cpfBox = new HBox(93, cpfLabel, cpfField);

        // Data de nascimento (DD / MM / YY)
        Label dataLabel = new Label("Data de Nascimento:");
        TextField diaField = new TextField();
        diaField.setPromptText("DD");
        diaField.setPrefWidth(50);

        TextField mesField = new TextField();
        mesField.setPromptText("MM");
        mesField.setPrefWidth(50);

        TextField anoField = new TextField();
        anoField.setPromptText("YY");
        anoField.setPrefWidth(50);

        HBox nascimentoBox = new HBox(5, dataLabel, diaField, new Label("/"), mesField, new Label("/"), anoField);

        // Endereço + Cidade/UF
        Label enderecoLabel = new Label("Endereço:");
        TextField cidadeField = new TextField();
        cidadeField.setPromptText("Cidade");

        TextField ufField = new TextField();
        ufField.setPromptText("UF");
        ufField.setPrefWidth(50);

        HBox cidadeUfBox = new HBox(5, cidadeField, new Label("/"), ufField);
        HBox enderecoBox = new HBox(72, enderecoLabel, cidadeUfBox);

        // Botões
        ImageView iconSalvar = new ImageView(new Image(getClass().getResourceAsStream("/assets/salvar.png")));
        iconSalvar.setFitHeight(16);
        iconSalvar.setFitWidth(16);
        Button btnSalvar = new Button("Salvar", iconSalvar);
        Button btnCancelar = new Button("Cancelar");
        HBox botoesBox = new HBox(10, btnSalvar, btnCancelar);
        botoesBox.setAlignment(Pos.BOTTOM_RIGHT);
        botoesBox.setPadding(new Insets(10, 0, 0, 0));

        camposBox.getChildren().addAll(nomeBox, cpfBox, nascimentoBox, enderecoBox);
        VBox campoDireita = new VBox(20, camposBox, botoesBox);

        // Layout principal
        HBox principalBox = new HBox(30, fotoBox, campoDireita);
        principalBox.setPadding(new Insets(20));
        principalBox.setAlignment(Pos.TOP_LEFT);

        // Ações dos botões
        btnSalvar.setOnAction(e -> {
            String nome = nomeField.getText().trim();
            String cpf = cpfField.getText().trim();
            String dia = diaField.getText().trim();
            String mes = mesField.getText().trim();
            String ano = anoField.getText().trim();
            String cidade = cidadeField.getText().trim();
            String uf = ufField.getText().trim();

            if (nome.isEmpty() || cpf.isEmpty() || dia.isEmpty() || mes.isEmpty() ||
                ano.isEmpty() || cidade.isEmpty() || uf.isEmpty()) {
                showError("Campos obrigatórios não preenchidos", "Preencha todos os campos.");
                return;
            }

            if (!cpf.matches("\\d{11}")) {
                showError("CPF inválido", "O CPF deve conter exatamente 11 números.");
                return;
            }

            if (!uf.matches("[a-zA-Z]{2}")) {
                showError("UF inválido", "O UF deve conter exatamente 2 letras.");
                return;
            }

            LocalDate dataNascimento;
            try {
                int d = Integer.parseInt(dia);
                int m = Integer.parseInt(mes);
                int a = Integer.parseInt(ano);
                LocalDate nascimento = LocalDate.of(a, m, d);
                if (nascimento.isAfter(LocalDate.now())) {
                    showError("Data inválida", "Verifique o ano.");
                    return;
                }
            } catch (Exception ex) {
                showError("Data inválida", "Verifique se a data está correta.");
                return;
            }

            try {
                String dataNasc = dia + mes + ano;
                PacienteEntity paciente = new PacienteEntity();
                paciente.setNome(nome);
                paciente.setCpf(cpf);
                paciente.setDataNasc(dataNasc);
                paciente.setCidade(cidade);
                paciente.setEstado(uf);
                if (fotoBytes[0] != null) {
                    paciente.setFoto(fotoBytes[0]);
                }

                SistemaService service = new SistemaService();
                service.cadastrarPaciente(paciente);

                Alert sucesso = new Alert(Alert.AlertType.INFORMATION);
                sucesso.setTitle("Paciente Cadastrado");
                sucesso.setHeaderText(null);
                sucesso.setContentText("Paciente cadastrado com sucesso!");
                sucesso.showAndWait();

                stage.close();
            } catch (Exception ex) {
                showError("Erro ao salvar paciente", ex.getMessage());
                ex.printStackTrace();
            }
        });

        btnCancelar.setOnAction(e -> stage.close());

        Scene scene = new Scene(principalBox, 550, 250);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setAlwaysOnTop(true);
        JanelaUtils.aplicarIcone(stage);
        stage.show();
    }

    public Stage startComPaciente(PacienteEntity paciente) {

        final byte[][] fotoNova = new byte[1][];

        Stage stage = new Stage();
        stage.setTitle("Alterar Paciente");

        VBox fotoBox = new VBox();
        fotoBox.setPrefSize(150, 150);
        fotoBox.setStyle("-fx-border-color: black; -fx-border-width: 2; -fx-alignment: center;");
        Image imagemPadrao = new Image(getClass().getResourceAsStream("/assets/semfoto.png"));
        ImageView imageView = new ImageView(imagemPadrao);
        imageView.setFitHeight(140);
        imageView.setFitWidth(140);
        imageView.setPreserveRatio(true);
        if (paciente.getFoto() != null) {
            imageView.setImage(new Image(new ByteArrayInputStream(paciente.getFoto())));
        } else {
            imageView.setImage(imagemPadrao);
        }
        fotoBox.setAlignment(Pos.CENTER);
        Button btnSelecionarFoto = new Button("Selecionar Foto");
        btnSelecionarFoto.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Selecionar Foto");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg", "*.bmp")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                try {
                    Image novaImagem = new Image(new FileInputStream(file));
                    imageView.setImage(novaImagem);

                    // Converter imagem para byte[]
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    BufferedImage bufferedImage = javax.imageio.ImageIO.read(file);
                    javax.imageio.ImageIO.write(bufferedImage, "png", baos); // você pode detectar a extensão real se quiser
                    paciente.setFoto(baos.toByteArray());
                    fotoNova[0] = baos.toByteArray();

                } catch (IOException ex) {
                    showError("Erro na imagem","Erro ao carregar a imagem.");
                    ex.printStackTrace();
                }
            }
        });
        Button btnRemoverFoto = new Button("Remover Foto");
        btnRemoverFoto.setOnAction(e -> {
            imageView.setImage(imagemPadrao);
            fotoNova[0] = null;         
            paciente.setFoto(null);         
        });

        VBox botoesFoto = new VBox(10, btnSelecionarFoto, btnRemoverFoto);
        botoesFoto.setAlignment(Pos.CENTER);
        fotoBox.getChildren().addAll(imageView, botoesFoto);


        VBox camposBox = new VBox(15);
        camposBox.setPadding(new Insets(10));
        camposBox.setAlignment(Pos.TOP_LEFT);

        TextField nomeField = new TextField(paciente.getNome());
        HBox nomeBox = new HBox(80, new Label("Nome:"), nomeField);

        TextField cpfField = new TextField(paciente.getCpf());
        cpfField.setDisable(true); // CPF não pode ser alterado
        HBox cpfBox = new HBox(93, new Label("CPF:"), cpfField);

        String data = paciente.getDataNasc(); // já vem como "DDMMYYYY"
        TextField diaField = new TextField(data.substring(0, 2));
        TextField mesField = new TextField(data.substring(2, 4));
        TextField anoField = new TextField(data.substring(4));
        diaField.setPrefWidth(50);
        mesField.setPrefWidth(50);
        anoField.setPrefWidth(70);

        HBox nascimentoBox = new HBox(5, new Label("Data de Nascimento:"), diaField, new Label("/"), mesField, new Label("/"), anoField);

        TextField cidadeField = new TextField(paciente.getCidade());
        TextField ufField = new TextField(paciente.getEstado());
        ufField.setPrefWidth(50);
        HBox enderecoBox = new HBox(72, new Label("Endereço:"), new HBox(5, cidadeField, new Label("/"), ufField));

        ImageView iconSalvar = new ImageView(new Image(getClass().getResourceAsStream("/assets/salvar.png")));
        iconSalvar.setFitHeight(16);
        iconSalvar.setFitWidth(16);
        Button btnSalvar = new Button("Salvar", iconSalvar);
        Button btnCancelar = new Button("Cancelar");
        HBox botoesBox = new HBox(10, btnSalvar, btnCancelar);
        botoesBox.setAlignment(Pos.BOTTOM_RIGHT);
        botoesBox.setPadding(new Insets(10, 0, 0, 0));

        btnSalvar.setOnAction(e -> {
            String nome = nomeField.getText().trim();
            String cidade = cidadeField.getText().trim();
            String uf = ufField.getText().trim();
            String dia = diaField.getText().trim();
            String mes = mesField.getText().trim();
            String ano = anoField.getText().trim();

            if (dia.length() == 1) dia = "0" + dia;
            if (mes.length() == 1) mes = "0" + mes;

            if (nome.isEmpty() || cidade.isEmpty() || uf.isEmpty() || dia.isEmpty() || mes.isEmpty() || ano.isEmpty()) {
                showError("Campos obrigatórios não preenchidos", "Preencha todos os campos.");
                return;
            }

            if (!uf.matches("[A-Za-z]{2}")) {
                showError("UF inválido", "O UF deve conter exatamente 2 letras.");
                return;
            }

            if (!dia.matches("\\d{2}") || !mes.matches("\\d{2}") || !ano.matches("\\d{4}")) {
                showError("Data inválida", "Dia e mês devem conter 2 dígitos, e o ano deve conter 4 dígitos numéricos.");
                return;
            }

            try {
                int d = Integer.parseInt(dia);
                int m = Integer.parseInt(mes);
                int a = Integer.parseInt(ano);
                LocalDate nascimento = LocalDate.of(a, m, d);
                if (nascimento.isAfter(LocalDate.now())) {
                    showError("Data inválida", "A data de nascimento não pode estar no futuro.");
                    return;
                }
            } catch (Exception ex) {
                showError("Data inválida", "Verifique se a data está correta.");
                return;
            }

            String novaData = dia + mes + ano;

            paciente.setNome(nome);
            paciente.setCidade(cidade);
            paciente.setEstado(uf.toUpperCase());
            paciente.setDataNasc(novaData);
            if (fotoNova[0] != null) {
                paciente.setFoto(fotoNova[0]);
            }

            SistemaService service = new SistemaService();
            service.atualizarPaciente(paciente);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sucesso");
            alert.setHeaderText(null);
            alert.setContentText("Paciente atualizado com sucesso!");
            alert.showAndWait();
            stage.close();
        });

        btnCancelar.setOnAction(e -> stage.close());

        camposBox.getChildren().addAll(nomeBox, cpfBox, nascimentoBox, enderecoBox);
        VBox campoDireita = new VBox(20, camposBox, botoesBox);

        HBox principalBox = new HBox(30, fotoBox, campoDireita);
        principalBox.setPadding(new Insets(20));
        principalBox.setAlignment(Pos.TOP_LEFT);

        Scene scene = new Scene(principalBox, 550, 250);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setAlwaysOnTop(true);
        stage.show();
        JanelaUtils.aplicarIcone(stage);
        return stage;
    }

    private void showError(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
