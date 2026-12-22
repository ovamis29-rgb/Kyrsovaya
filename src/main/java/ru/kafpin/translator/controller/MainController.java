package ru.kafpin.translator.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.kafpin.translator.MainApplication;
import ru.kafpin.translator.compiler.Coder;
import ru.kafpin.translator.compiler.Leckser;
import ru.kafpin.translator.compiler.Semantics;
import ru.kafpin.translator.compiler.SintaxLL;
import ru.kafpin.translator.model.Token;
import ru.kafpin.translator.model.Token.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;


public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    @FXML
    private TableColumn<Map.Entry<String, String[]>, String> nameColumn;
    @FXML
    private TableColumn<Map.Entry<String, String[]>, String> typeColumn;
    @FXML
    private TableColumn<Map.Entry<String, String[]>, String> valueColumn;
    @FXML
    private Accordion accordion;
    @FXML
    private TextArea consolTextArea;
    @FXML
    private TextArea codeTextArea;
    @FXML
    private ListView polisListView;
    @FXML
    private TableView<Map.Entry<String, String[]>> varsTable;
    @FXML
    private TitledPane lexisTitlePane;
    @FXML
    private ListView<String> examplesListview;
    @FXML
    private Button loadBtn;
    @FXML
    private Button clearBtn;
    @FXML
    private Button runBtn;
    @FXML
    private ListView<OutToken> tokensListView;
    @FXML
    private ListView<String> wordsListView;
    @FXML
    private ListView<String> delimetrsListView;
    @FXML
    private ListView<String> identfListView;
    @FXML
    private ListView<String> literalsListView;

    private Semantics semantics;
    private Coder coder;

    private final ObservableList<String> examples = FXCollections.observableArrayList();
    private final ObservableList<OutToken> tokens = FXCollections.observableArrayList();
    private final ObservableList<String> words = FXCollections.observableArrayList();
    private final ObservableList<String> delimetrs = FXCollections.observableArrayList();
    private final ObservableList<String> identifiers = FXCollections.observableArrayList();
    private final ObservableList<String> literals = FXCollections.observableArrayList();
    private final ObservableList<String> polis = FXCollections.observableArrayList();

    @FXML
    void initialize(){
        File folder = new File("src/main/resources/ru/kafpin/translator/examples");
        String[] exmpls = folder.list();
        List<String> names = Arrays.stream(exmpls)
                .map(name -> {
                    int dot = name.lastIndexOf('.');
                    return dot > 0 ? name.substring(0, dot) : name;
                })
                .toList();
        examples.addAll(names);
        examplesListview.setItems(examples);
        words.addAll(Token.serviceWords);
        wordsListView.setItems(words);
        delimetrs.addAll(Token.delimetrs);
        delimetrsListView.setItems(delimetrs);
        examplesListview.setOnMouseClicked(event -> {
            String selected = examplesListview.getSelectionModel().getSelectedItem();
            if (selected != null) {
                loadExample(selected);
            }
        });
        accordion.setExpandedPane(lexisTitlePane);
        varsTable.setPlaceholder(new Label("Пока переменных, увы, нет"));
        nameColumn.setCellValueFactory(elm ->
                new SimpleStringProperty(elm.getValue().getKey()));
        typeColumn.setCellValueFactory(elm -> {
            String[] info = elm.getValue().getValue();
            return new SimpleStringProperty(info[0] != null ? info[0] : "");
        });
        valueColumn.setCellValueFactory(elm -> {
            String[] info = elm.getValue().getValue();
            return new SimpleStringProperty(info[1] != null ? info[1] : "");
        });
    }
    private void loadExample(String selected) {
        clean();
        try {
            logger.info("Загрузка примера: {}", selected);
            String code = Files.readString(
                    Path.of("src/main/resources/ru/kafpin/translator/examples/"+selected+".c"));
            codeTextArea.setText(code);
        } catch (IOException e) {
            logger.error("Не удалось открыть файл: {}", selected, e);
            codeTextArea.setText("Не удалось открыть файл: " + selected + ".c");
            e.printStackTrace();
        }
    }

    private void clean(){
        tokens.clear();
        literals.clear();
        identifiers.clear();
        consolTextArea.clear();
        polisListView.getItems().clear();
        varsTable.getItems().clear();
        polis.clear();
    }

    @FXML
    public void load() {
        clean();
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите файл с кодом программы");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Файлы Си", "*.c"));
        File file = chooser.showOpenDialog(MainApplication.getStage());
        if(file!=null){
            try{
                logger.info("Загрузка файла: {}", file.getName());
                String code = Files.readString(file.toPath());
                consolTextArea.setText(code);
            } catch (IOException e) {
                logger.error("Ошибка загрузки файла: {}", file.getName(), e);
                throw new RuntimeException(e);
            }
        }
    }

    @FXML
    public void clear() {
        tokens.clear();
        consolTextArea.clear();
        literals.clear();
        identifiers.clear();
        polisListView.getItems().clear();
        varsTable.getItems().clear();
        polis.clear();
        codeTextArea.clear();
    }
    private void cleanText() {
        tokens.clear();
        consolTextArea.clear();
        literals.clear();
        identifiers.clear();
        polisListView.getItems().clear();
        varsTable.getItems().clear();
        polis.clear();
    }

    @FXML
    public void save() {
        String selected = examplesListview.getSelectionModel().getSelectedItem();
        if (selected == null) {
            logger.warn("Файл для сохранения не выбран");
            consolTextArea.setText("Файл для сохранения не выбран\n");
            return;
        }
        try {
            Path path = Path.of("src/main/resources/ru/kafpin/translator/examples/"
                    + selected + ".txt");
            Files.writeString(path, codeTextArea.getText());
            logger.info("Файл сохранён: {}.txt", selected);
            consolTextArea.appendText("Файл сохранён: " + selected + ".txt\n");
        } catch (IOException e) {
            logger.error("Не удалось сохранить файл: {}", selected, e);
            consolTextArea.setText("Не удалось сохранить файл: " + selected + ".txt\n");
            e.printStackTrace();
        }
    }

    @FXML
    public void run() {
        logger.info("Запуск трансляции");
        cleanText();
        String code = codeTextArea.getText();

        semantics = new Semantics();
        coder = new Coder();


        if (code == null || code.trim().isEmpty()) {
            return;
        }
        Leckser.reset();
        try {
            String[] lines = code.split("\\R", -1);
            List<Token> allTokens = new ArrayList<>();
            for (int i = 0; i < lines.length; i++) {
                List<Token> lineTokens = Leckser.detection(lines[i], i + 1);
                allTokens.addAll(lineTokens);
            }
            if (!Leckser.getErrors().isEmpty()) {
                logger.error("Лексические ошибки: {}", Leckser.getErrors());
                consolTextArea.appendText("Лексические ошибки:\n" +
                        String.join("\n", Leckser.getErrors())+"\n");
                return;
            }else{
                logger.info("Лексический анализ успешен");
                consolTextArea.appendText("Успешный лексический анализ\n");
            }
            Leckser.intermTables(allTokens);
            List<OutToken> outTokens = Leckser.finalTokens(allTokens);
            tokens.addAll(outTokens);
            tokensListView.setItems(tokens);

            identifiers.addAll(Token.identifiers);
            identfListView.setItems(identifiers);
            literals.addAll(Token.literals);
            literalsListView.setItems(literals);

            //синтаксис
            SintaxLL parser = new SintaxLL(outTokens,semantics);
            int errCode = parser.prog();
            if(errCode!=-1){
                logger.error("Синтаксическая ошибка: {}", parser.error(errCode));
                consolTextArea.appendText("Синтаксические ошибки: "+parser.error(errCode)+"\n");
                return;
            }else{
                logger.info("Синтаксический анализ успешен");
                consolTextArea.appendText("Успешный синтаксический анализ\n");
            }
            //семантика
            varsTable.setItems(FXCollections.observableArrayList(semantics.getVariables().entrySet()));
            polis.addAll(semantics.getPoliz());
            polisListView.setItems(polis);
            List<String> semErrors = semantics.getSemanticErrors();
            List<String> semWarnings = semantics.getSemanticWarnings();
            for(String e: semantics.getPoliz()){
                System.out.println(e);
            }
            if (!semErrors.isEmpty()) {
                String uniqueue = semErrors.stream().distinct().collect(Collectors.joining("\n"));
                logger.error("Семантические ошибки: {}", uniqueue);
                consolTextArea.appendText("Семантические ошибки: "+String.join("\n", uniqueue));
            }else{
                logger.info("Семантический анализ успешен");
                consolTextArea.appendText("Успешный семантический анализ\n");
            }
            if (!semWarnings.isEmpty()) {
                logger.warn("Семантические предупреждения: {}", semWarnings);
                consolTextArea.appendText("\n"+String.join("\n", semWarnings));
            }
            if (!semErrors.isEmpty()) {
                return;
            }
            coder.generate(semantics.getPoliz());
            logger.info("Генерация кода успешна");
            consolTextArea.appendText(coder.getCode().stream()
                    .collect(Collectors.joining("\n")));
            consolTextArea.appendText("\nУспешная генерация кода\n");

        }catch (Exception e) {
            logger.error("Ошибка ввода-вывода: {}", e.getMessage(), e);
            consolTextArea.setText("Ошибка ввода-вывода: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
