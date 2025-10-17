package com.example.sudokugame.controller;

import com.example.sudokugame.model.Sudoku;
import com.example.sudokugame.view.GameStage;
import com.example.sudokugame.view.WelcomeStage;
import com.example.sudokugame.view.alert.AlertBox;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.IOException;

/**
 * Controller for managing the Sudoku game actions, including input validation,
 * suggestion generation, and navigation between screens.
 */
/**
 * GameController - brief description.
 * Part of the Sudoku project. Contains responsibilities related to its role.
 * Documentation written in English; concise and practical.
 * 
 * Authors:
 *  Hector Ivan Sanchez - 2340635
 *  Juan Salazar Caicedo - 2344293
 *
 * Emails:
 *  hector.ivan.sanchez@correounivalle.edu.co
 *  juan.salazar.caicedo@correounivale.edu.co
 */

public class GameController {

    @FXML
    private GridPane gridPane; // The grid container for the Sudoku board
    private Sudoku sudoku = new Sudoku(); // The Sudoku game model
    private boolean[][] isSuggested = new boolean[6][6]; // Tracks if a cell was suggested

    /**
     * Initializes the game controller by setting up the Sudoku grid, and styles,
     * and assigning event handlers for cell validation.
     */
    public void initialize() {
        gridPane.getChildren().clear(); // Clear the grid before adding new cells

        gridPane.getColumnConstraints().clear();
        gridPane.getRowConstraints().clear();

        for (int i = 0; i < 6; i++) {
            ColumnConstraints colConst = new ColumnConstraints();
            colConst.setPercentWidth(100.0 / 6);
            gridPane.getColumnConstraints().add(colConst);

            RowConstraints rowConst = new RowConstraints();
            rowConst.setPercentHeight(100.0 / 6);
            gridPane.getRowConstraints().add(rowConst);
        }

        // Generate the 6x6 grid
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                TextField txt = new TextField();
                textFieldStyle(txt);
                int value = sudoku.getValue(i, j);
                if (value != 0) {
                    txt.setText(String.valueOf(value));
                    txt.setEditable(false);
                    txt.setBackground(new Background(new BackgroundFill(Color.rgb(240, 240, 240), null, null)));
                } else {
                    txt.clear();
                    txt.setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 255), null, null)));
                }
                gridPane.add(txt, j, i);
                onKeyTextField(txt, i, j);
            }
        }
    }

    /**
     * Configures real-time validation for each TextField in the grid, ensuring
     * the input adheres to Sudoku rules and constraints.
     */
    private void onKeyTextField(TextField txt, int row, int col) {
        txt.setOnKeyReleased(event -> {
            try {
                String input = txt.getText();
                if (input.isEmpty()) {
                    sudoku.setValue(row, col, 0);
                    return;
                }

                int number = Integer.parseInt(input);
                if (number < 1 || number > 6) {
                    new AlertBox().showMessage("Alerta", "Error", "Solo se permiten números entre 1 y 6.");
                    txt.clear();
                    return;
                }

                sudoku.setValue(row, col, number);

                if (!isValidSuggestion(row, col, number)) {
                    new AlertBox().showMessage("Alerta", "Error", "Número no permitido: ya existe en la fila, columna o bloque 2x3.");
                    txt.clear();
                    sudoku.setValue(row, col, 0);
                }

            } catch (NumberFormatException e) {
                new AlertBox().showMessage("Alerta", "Error", "Solo puedes ingresar números.");
                txt.clear();
                sudoku.setValue(row, col, 0);
            }
        });
    }

    /**
     * Provides a hint using the model's internal solver (unlimited and always valid).
     */
    @FXML
    public void onHandleButtonHelp(ActionEvent event) {
        boolean success = sudoku.giveHint();

        if (!success) {
            new AlertBox().showMessage("Ayuda", "Sugerencia no disponible", "No se encontró ninguna sugerencia válida.");
            return;
        }

        refreshBoardColors();
    }

    /**
     * Refreshes the board UI based on the current model state.
     */
    private void refreshBoardColors() {
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                TextField txt = getTextFieldAtPosition(i, j);
                int value = sudoku.getValue(i, j);
                if (txt != null) {
                    if (sudoku.isFixed(i, j)) {
                        txt.setText(String.valueOf(value));
                        txt.setEditable(false);
                        txt.setBackground(new Background(new BackgroundFill(Color.rgb(240, 240, 240), null, null)));
                    } else if (value != 0) {
                        txt.setText(String.valueOf(value));
                        txt.setBackground(new Background(new BackgroundFill(Color.LIGHTGREEN, null, null)));
                    } else {
                        txt.clear();
                        txt.setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 255), null, null)));
                    }
                }
            }
        }
    }

    /**
     * Validates if a suggested number can be placed in a cell, ensuring no duplication
     * in the row, column, or 2x3 block.
     */
    private boolean isValidSuggestion(int row, int col, int number) {
        // Validate the row
        for (int c = 0; c < 6; c++) {
            if (c != col && sudoku.getValue(row, c) == number) return false;
        }

        // Validate the column
        for (int r = 0; r < 6; r++) {
            if (r != row && sudoku.getValue(r, col) == number) return false;
        }

        // Validate the 2x3 block
        int startRow = (row / 2) * 2;
        int startCol = (col / 3) * 3;
        for (int r = startRow; r < startRow + 2; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if ((r != row || c != col) && sudoku.getValue(r, c) == number) return false;
            }
        }

        return true;
    }

    /**
     * Retrieves the TextField at a specific position in the grid.
     */
    private TextField getTextFieldAtPosition(int row, int col) {
        for (var node : gridPane.getChildren()) {
            if (GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == col) {
                return (TextField) node;
            }
        }
        return null;
    }

    /**
     * Handles the confirm button click, showing a message that confirms the game state.
     */
    @FXML
    public void onHandleButtonConfirm(ActionEvent event) {
        if (sudoku.isSolved()) {
            new AlertBox().showMessageInformation("¡Felicidades!", "Juego Completado", "Has completado el Sudoku correctamente.");
            sudoku.reset();
            initialize();
        } else {
            new AlertBox().showMessage("Error", "Sudoku incompleto", "El Sudoku no está completado correctamente. Sigue intentando.");
        }
    }

    /**
     * Returns the player to the welcome screen when the back button is clicked.
     */
    @FXML
    public void onHandleButtonBackToPlay(ActionEvent actionEvent) throws IOException {
        GameStage.deleteInstance();
        WelcomeStage.getInstance();
    }

    /**
     * Applies custom styling to each TextField in the Sudoku grid.
     */
    public TextField textFieldStyle(TextField txt) {
        txt.setMaxWidth(70);
        txt.setMaxHeight(70);
        txt.setFont(new Font("Verdana", 20));
        txt.setAlignment(Pos.CENTER);
        return txt;
    }
}
