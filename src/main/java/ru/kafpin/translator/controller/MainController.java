package ru.kafpin.translator.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import ru.kafpin.translator.MainApplication;
import ru.kafpin.translator.compiler.Coder;
import ru.kafpin.translator.compiler.Leckser;
import ru.kafpin.translator.compiler.Semantics;
import ru.kafpin.translator.compiler.SintaxLL;
import ru.kafpin.translator.model.Token;
import ru.kafpin.translator.model.Token.*;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class MainController {
    @FXML
    private TableColumn<Map.Entry<String, String[]>, String> nameColumn;
    @FXML
    private TableColumn<Map.Entry<String, String[]>, String> typeColumn;
    @FXML
    private TableColumn<Map.Entry<String, String[]>, String> valueColumn;
    @FXML
    private Accordion accordion;
    @FXML
    private TextArea lexisTextArea;
    @FXML
    private ListView polisListView;
    @FXML
    private TableView<Map.Entry<String, String[]>> varsTable;
    @FXML
    private TitledPane lexisTitlePane;
    @FXML
    private TitledPane semanticsTitledPane;
    @FXML
    private TitledPane consolTitledPane;
    @FXML
    private TextArea codeTextArea;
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
    @FXML
    private TextArea generatedCodeTextArea;
    @FXML
    private TextArea analyseTextArea;
    @FXML
    private TextArea semanticsTextArea;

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
        examples.addAll("switchExample", "arithmeticExample");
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
            String code = Files.readString(
                    Path.of("src/main/resources/ru/kafpin/translator/examples/"+selected+".txt"));
            codeTextArea.setText(code);
        } catch (IOException e) {
            codeTextArea.setText("Не удалось открыть файл: " + selected + ".txt");
            e.printStackTrace();
        }
    }

    private void clean(){
        tokens.clear();
        lexisTextArea.clear();
        generatedCodeTextArea.clear();
        literals.clear();
        identifiers.clear();
        semanticsTextArea.clear();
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
                new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt"));
        File file = chooser.showOpenDialog(MainApplication.getStage());
        if(file!=null){
            try{
                String code = Files.readString(file.toPath());
                codeTextArea.setText(code);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @FXML
    public void clear() {
        tokens.clear();
        lexisTextArea.clear();
        generatedCodeTextArea.clear();
        literals.clear();
        identifiers.clear();
        semanticsTextArea.clear();
        polisListView.getItems().clear();
        varsTable.getItems().clear();
        polis.clear();
    }
    @FXML
    public void run() {
        String code = codeTextArea.getText();

        clear();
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
                lexisTextArea.setText("Лексические ошибки:\n" +
                        String.join("\n", Leckser.getErrors()));
                return;
            }else{
                lexisTextArea.appendText("Успешный лексический анализ\n");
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
                lexisTextArea.setText(parser.error(errCode));
                return;
            }else{
                lexisTextArea.appendText("Успешный синтаксический анализ\n");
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
                semanticsTextArea.setText(String.join("\n", uniqueue));
            }else{
                semanticsTextArea.appendText("Успешный семантический анализ\n");
            }
            if (!semWarnings.isEmpty()) {
                semanticsTextArea.appendText("\n"+String.join("\n", semWarnings));
            }
            if (!semErrors.isEmpty()) {
                return;
            }
            coder.generate(semantics.getPoliz());
            generatedCodeTextArea.appendText(coder.getCode().stream()
                    .collect(Collectors.joining("\n")));
            generatedCodeTextArea.appendText("\nУспешная генерация кода\n");

        }catch (Exception e) {
            generatedCodeTextArea.setText("Ошибка ввода-вывода: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
