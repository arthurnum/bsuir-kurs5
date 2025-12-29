package org.openjfx;

import java.io.File;
import java.io.IOException;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        var statusLabel = new Label(Pfctl.GetStatus());

        ObservableList<String> tables = FXCollections.observableArrayList(Pfctl.GetAllTables());
        var tableList = new ListView<String>(tables);

        ObservableList<String> ips = FXCollections.observableArrayList();
        var ipList = new ListView<String>(ips);

        tableList.setOnMouseClicked(event -> {
            var item = tableList.getSelectionModel().getSelectedItem();
            if (item != null) {
                ips.setAll(Pfctl.ShowTable(item));
                ipList.getSelectionModel().selectFirst();
            }
        });

        var tableNameInput = new TextField();
        var createTableBtn = new Button("Create table");
        createTableBtn.setOnAction(event -> {
            var tName = tableNameInput.getText().trim();
            if (!tName.isEmpty()) {
                Pfctl.AddAnchor(tName);
                Pfctl.LoadSampleConf();
                Pfctl.BlockTable(tName);
                Pfctl.InitTable(tName);
                tables.add(tName);
                tableList.getSelectionModel().selectLast();
                tableNameInput.clear();
            }
        });

        var deleteTableBtn = new Button("Delete table");
        deleteTableBtn.setOnAction(event -> {
            var tableName = tableList.getSelectionModel().getSelectedItem();
            if (tableName != null) {
                Pfctl.DeleteTable(tableName);
                Pfctl.EraseAnchor(tableName);
                tables.remove(tableName);
                var nextTable = tableList.getSelectionModel().getSelectedItem();
                if (nextTable == null) {
                    ips.clear();
                } else {
                    ips.setAll(Pfctl.ShowTable(nextTable));
                    ipList.getSelectionModel().selectFirst();
                }
            }
        });

        HBox pfServiceControls = new HBox(4);
        var runPfButton = new Button("Start");
        runPfButton.setOnAction(event -> {
            Pfctl.Start();
            statusLabel.setText(Pfctl.GetStatus());
        });
        var stopPfButton = new Button("Stop");
        stopPfButton.setOnAction(event -> {
            Pfctl.Stop();
            Pfctl.SaveSampleConf();
            statusLabel.setText(Pfctl.GetStatus());
        });
        var logButton = new Button("Log");
        logButton.setOnAction(event -> {
            Pfctl.ShowLog();
        });
        pfServiceControls.getChildren().addAll(
            runPfButton, stopPfButton, logButton
        );

        // IPs list controls
        VBox ipsControls = new VBox(4);
        var ipInput = new TextField();
        var addIPButton = new Button("Add");
        addIPButton.setOnAction(event -> {
            var ip = ipInput.getText().trim();
            var tableName = tableList.getSelectionModel().getSelectedItem();
            if (!ip.isEmpty() && tableName != null) {
                Pfctl.AddIPToTable(tableName, ip);
                ips.add(ip);
                ipList.getSelectionModel().selectLast();
                ipInput.clear();
            }
        });
        var deleteIPButton = new Button("Delete");
        deleteIPButton.setOnAction(event -> {
            var ip = ipList.getSelectionModel().getSelectedItem();
            var tableName = tableList.getSelectionModel().getSelectedItem();
            Pfctl.DeleteIPFromTable(tableName, ip);
            ips.remove(ip);
        });
        ipsControls.getChildren().addAll(
            ipInput, addIPButton, deleteIPButton
        );
        // -----

        var layout = new GridPane();
        layout.setPadding(new Insets(2));
        layout.setVgap(4);
        layout.setHgap(4);
        GridPane.setConstraints(tableNameInput, 0, 0);
        GridPane.setConstraints(createTableBtn, 1, 0);
        GridPane.setConstraints(statusLabel, 2, 0);
        GridPane.setConstraints(pfServiceControls, 3, 0);
        GridPane.setConstraints(tableList, 0, 1);
        GridPane.setConstraints(deleteTableBtn, 1, 1, 1, 1, HPos.LEFT, VPos.TOP);
        GridPane.setConstraints(ipList, 2, 1);
        GridPane.setConstraints(ipsControls, 3, 1);
        layout.getChildren().addAll(
            tableNameInput,
            createTableBtn,
            tableList,
            deleteTableBtn,
            statusLabel,
            pfServiceControls,
            ipList,
            ipsControls
        );

        var scene = new Scene(layout, 768, 480);
        stage.setScene(scene);
        stage.show();
        layout.requestFocus();
    }

    private static void initConfigFile() throws IOException {
        File file = new File("/opt/sample_ips.conf");
        file.createNewFile();
    }

    public static void main(String[] args) throws IOException {
        initConfigFile();
        Pfctl.LoadSampleConf();
        launch();
        Pfctl.SaveSampleConf();
    }
}
