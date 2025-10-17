package com.example.sudokugame.view.alert;

/**
 * Interface defining a standard method for showing alert messages in the game.
 */
/**
 * IAlertBox - brief description.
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

public interface IAlertBox {

    /**
     * Displays an alert with a specific title, header, and content.
     *
     * @param title   The title of the alert window.
     * @param header  The header text of the alert.
     * @param content The content message of the alert.
     */
    void showMessage(String title, String header, String content);
}
