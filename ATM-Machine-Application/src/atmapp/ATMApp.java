// src/atmapp/ATMApp.java

import javafx.application.Application; // Import JavaFX application class
import javafx.scene.Scene; // Import Scene class for UI
import javafx.scene.control.*; // Import JavaFX controls (buttons, text fields, etc.)
import javafx.scene.layout.*; // Import layout classes
import javafx.stage.Stage; // Import Stage class for window
import javafx.scene.Node; // Import Node class for UI components

import java.sql.*; // Import SQL classes for database connectivity
import java.util.ArrayList; // Import ArrayList for transaction history
import java.util.List; // Import List interface

public class ATMApp extends Application { // Main class extending Application

    private Connection connection; // Database connection
    private int currentUserId; // Current logged-in user ID
    private double balance; // Current balance of the user
    private List<String> transactionHistory = new ArrayList<>(); // List to store transaction history
    private Stage primaryStage; // Primary stage for the application
    private Scene loginScene, mainMenuScene, adminScene; // Scenes for login, main menu, and admin

    // Hardcoded admin credentials
    private static final String ADMIN_USERNAME = "admin"; // Admin username
    private static final String ADMIN_PASSWORD = "admin123"; // Admin password

    public static void main(String[] args) { // Main method
        launch(args); // Launch the JavaFX application
    }

    @Override
    public void start(Stage primaryStage) { // Start method for JavaFX application
        this.primaryStage = primaryStage; // Set primary stage
        primaryStage.setTitle("ATM Machine"); // Set title of the window
        primaryStage.setWidth(600); // Set initial width
        primaryStage.setHeight(400); // Set initial height

        // Connect to the database
        connectToDatabase(); // Call method to connect to the database

        // Login Screen
        
        VBox loginLayout = new VBox(10); // Create a vertical box layout with spacing
        loginLayout.setAlignment(javafx.geometry.Pos.CENTER); // Center the VBox
        loginLayout.setStyle("-fx-padding: 20; -fx-background-color: #f0f8ff;"); // Set background color and padding

        TextField accountNumberField = new TextField(); // Create a text field for account number
        accountNumberField.setPromptText("Account Number"); // Set placeholder text
        accountNumberField.setMinSize(200, 30); // Set minimum size for the field
        PasswordField pinField = new PasswordField(); // Create a password field for PIN
        pinField.setPromptText("PIN"); // Set placeholder text
        pinField.setMinSize(200, 30); // Set minimum size for the field
        Button loginButton = new Button("Login"); // Create a login button
        Button adminButton = new Button("Admin Login"); // Create an admin login button

        // Set colors for buttons
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // Green button
        adminButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;"); // Blue button

        // Set equal size for buttons
        loginButton.setMinSize(150, 50); // Set minimum size for login button
        adminButton.setMinSize(150, 50); // Set minimum size for admin button

        // Action for login button
        loginButton.setOnAction(e -> {
            if (authenticate(accountNumberField.getText(), pinField.getText())) { // Authenticate user using account number
                primaryStage.setScene(mainMenuScene); // Switch to main menu scene
                primaryStage.setMaximized(false); // Disable full screen
                primaryStage.show(); // Show the stage
            } else {
                showAlert("Login Failed", "Invalid account number or PIN."); // Show error alert
            }
        });

        // Action for admin button
        adminButton.setOnAction(e -> showAdminLogin()); // Show admin login dialog
         
        loginLayout.getChildren().addAll(accountNumberField, pinField, loginButton, adminButton); // Add components to layout
        loginScene = new Scene(new StackPane(loginLayout), 600, 400); // Create scene with login layout
        primaryStage.setScene(loginScene); // Set the scene to the primary stage
        primaryStage.show(); // Show the primary stage

        // Main Menu
        GridPane mainMenuLayout = new GridPane(); // Create a grid layout for the main menu
        mainMenuLayout.setVgap(10); // Set vertical gap between rows
        mainMenuLayout.setHgap(10); // Set horizontal gap between columns
        mainMenuLayout.setAlignment(javafx.geometry.Pos.CENTER); // Center the grid

        // Create buttons for main menu
        Button checkBalanceButton = new Button("Check Balance");
        Button withdrawButton = new Button("Withdraw Cash");
        Button depositButton = new Button("Deposit Cash");
        Button transactionHistoryButton = new Button("Transaction History");
        Button transferFundsButton = new Button("Transfer Funds");
        Button changePinButton = new Button("Change PIN"); // New button for changing PIN
        Button exitButton = new Button("Logout");

        // Set colors for main menu buttons
        checkBalanceButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // Green
        withdrawButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;"); // Blue
        depositButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;"); // Orange
        transactionHistoryButton.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;"); // Purple
        transferFundsButton.setStyle("-fx-background-color: #FFC107; -fx-text-fill: white;"); // Amber
        changePinButton.setStyle("-fx-background-color: #FF5722; -fx-text-fill: white;"); // Red
        exitButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;"); // Dark Red

        // Set actions for main menu buttons
        checkBalanceButton.setOnAction(e -> checkBalance()); // Check balance
        withdrawButton.setOnAction(e -> withdrawCash()); // Withdraw cash
        depositButton.setOnAction(e -> depositCash()); // Deposit cash
        transactionHistoryButton.setOnAction(e -> showTransactionHistory()); // Show transaction history
        transferFundsButton.setOnAction(e -> createTransferFundsScene()); // Navigate to transfer funds scene
        changePinButton.setOnAction(e -> changePin()); // Change PIN
        exitButton.setOnAction(e -> {
            // Clear the account number and PIN fields
            accountNumberField.clear(); // Clear account number field
            pinField.clear(); // Clear PIN field
            primaryStage.setScene(loginScene); // Exit to login scene
        }); // Exit to login scene

        // Add buttons to the grid
        mainMenuLayout.add(checkBalanceButton, 0, 0);
        mainMenuLayout.add(withdrawButton, 1, 0);
        mainMenuLayout.add(depositButton, 0, 1);
        mainMenuLayout.add(transactionHistoryButton, 1, 1);
        mainMenuLayout.add(transferFundsButton, 0, 2);
        mainMenuLayout.add(changePinButton, 1, 2);
        mainMenuLayout.add(exitButton, 0, 3,2,1);
        

        // Set equal button sizes
        for (Node node : mainMenuLayout.getChildren()) { // Iterate through children of the grid
            if (node instanceof Button) { // Check if the node is a button
                Button button = (Button) node; // Cast to Button
                button.setMinSize(150, 50); // Set minimum size for buttons
            }
        }
        
        exitButton.setMinSize(310, 50);
        
        mainMenuScene = new Scene(new StackPane(mainMenuLayout), 600, 400); // Create scene for main menu
        applyStyles(mainMenuLayout); // Apply styles to the main menu layout

        // Admin Page
        VBox adminLayout = new VBox(10); // Create a vertical box layout for admin
        adminLayout.setAlignment(javafx.geometry.Pos.CENTER); // Center the VBox
        adminLayout.setStyle("-fx-padding: 20; -fx-background-color: #e6e6fa;"); // Set background color and padding

        // Create fields for admin user creation
        TextField newAccountNumberField = new TextField(); // New account number field
        newAccountNumberField.setPromptText("New Account Number"); // Placeholder text
        PasswordField newPinField = new PasswordField(); // New PIN field
        newPinField.setPromptText("New PIN"); // Placeholder text
        TextField initialBalanceField = new TextField(); // Initial balance field
        initialBalanceField.setPromptText("Initial Balance"); // Placeholder text
        Button addUserButton = new Button("Add User"); // Button to add user
        Button backButton = new Button("Back to Login"); // Button to go back to login

        // Set colors for admin buttons
        addUserButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // Green
        backButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;"); // Orange

        addUserButton.setMinSize(150, 40); // Set minimum size for login button
        backButton.setMinSize(150, 40);

        // Set actions for admin buttons
        addUserButton.setOnAction(e -> addUser(newAccountNumberField.getText(), newPinField.getText(), initialBalanceField.getText())); // Add user
        backButton.setOnAction(e -> primaryStage.setScene(loginScene)); // Go back to login scene

        adminLayout.getChildren().addAll(newAccountNumberField, newPinField, initialBalanceField, addUserButton, backButton); // Add components to layout
        adminScene = new Scene(new StackPane(adminLayout), 600, 400); // Create scene for admin layout
        applyStyles(adminLayout); // Apply styles to the admin layout
    }

    private void connectToDatabase() { // Method to connect to the database
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/ATMDemo", "root", ""); // Connect to the database
        } catch (SQLException e) {
            e.printStackTrace(); // Print stack trace on error
        }
    }

    private boolean authenticate(String accountNumber, String pin) { // Method to authenticate user
        String query = "SELECT user_id, balance FROM Users WHERE account_number = ? AND pin = ?"; // SQL query
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setString(1, accountNumber); // Set account number parameter
            pstmt.setString(2, pin); // Set PIN parameter
            ResultSet rs = pstmt.executeQuery(); // Execute query
            if (rs.next()) { // If user found
                currentUserId = rs.getInt("user_id"); // Get user ID
                balance = rs.getDouble("balance"); // Get user balance
                return true; // Authentication successful
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Print stack trace on error
        }
        return false; // Authentication failed
    }

    private void showAdminLogin() { // Method to show admin login dialog
        Dialog<ButtonType> dialog = new Dialog<>(); // Create dialog
        dialog.setTitle("Admin Login"); // Set title
        dialog.setHeaderText("Enter Admin Credentials"); // Set header text

        // Admin username and password fields
        TextField adminUsernameField = new TextField(); // Admin username field
        adminUsernameField.setPromptText("Admin Username"); // Placeholder text
        PasswordField adminPasswordField = new PasswordField(); // Admin password field
        adminPasswordField.setPromptText("Admin Password"); // Placeholder text

        // Add fields to dialog
        VBox dialogPane = new VBox(10, adminUsernameField, adminPasswordField); // Create layout for dialog
        dialog.getDialogPane().setContent(dialogPane); // Set dialog content
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL); // Add buttons

        // Login button handler
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) { // If OK button clicked
                if (ADMIN_USERNAME.equals(adminUsernameField.getText()) && ADMIN_PASSWORD.equals(adminPasswordField.getText())) { // Check credentials
                    primaryStage.setScene(adminScene); // Switch to admin scene
                } else {
                    showAlert("Login Failed", "Invalid admin username or password."); // Show error alert
                }
            }
            return null; // Return null
        });

        dialog.showAndWait(); // Show dialog and wait for response
    }

    private void checkBalance() { // Method to check balance
        showAlert("Current Balance", "Your balance is: $" + balance); // Show balance alert
    }

    private void withdrawCash() { // Method to withdraw cash
        TextInputDialog dialog = new TextInputDialog(); // Create input dialog
        dialog.setTitle("Withdraw Cash"); // Set title
        dialog.setHeaderText("Enter amount to withdraw:"); // Set header text
        dialog.setContentText("Amount:"); // Set content text

        dialog.showAndWait().ifPresent(amountStr -> { // Show dialog and wait for input
            double amount = Double.parseDouble(amountStr); // Parse input to double
            if (amount <= balance) { // Check if sufficient balance
                balance -= amount; // Deduct amount from balance
                transactionHistory.add("Withdrew: $" + amount); // Add transaction to history
                updateBalanceInDatabase(); // Update balance in database
                showAlert("Success", "You have withdrawn: $" + amount); // Show success alert
            } else {
                showAlert("Error", "Insufficient funds."); // Show error alert
            }
        });
    }

    private void depositCash() { // Method to deposit cash
        TextInputDialog dialog = new TextInputDialog(); // Create input dialog
        dialog.setTitle("Deposit Cash"); // Set title
        dialog.setHeaderText("Enter amount to deposit:"); // Set header text
        dialog.setContentText("Amount:"); // Set content text

        dialog.showAndWait().ifPresent(amountStr -> { // Show dialog and wait for input
            double amount = Double.parseDouble(amountStr); // Parse input to double
            balance += amount; // Add amount to balance
            transactionHistory.add("Deposited: $" + amount); // Add transaction to history
            updateBalanceInDatabase(); // Update balance in database
            showAlert("Success", "You have deposited: $" + amount); // Show success alert
        });
    }

    private void createTransferFundsScene() {
        VBox transferLayout = new VBox(10); // Create a vertical box layout with spacing
        transferLayout.setAlignment(javafx.geometry.Pos.CENTER); // Center the VBox
        transferLayout.setStyle("-fx-padding: 20; -fx-background-color: #f0f8ff;"); // Set background color and padding

        TextField amountField = new TextField(); // Create a text field for amount
        amountField.setPromptText("Enter Amount"); // Set placeholder text
        amountField.setMinSize(200, 30); // Set minimum size for the field

        TextField recipientAccountField = new TextField(); // Create a text field for recipient account number
        recipientAccountField.setPromptText("Recipient Account Number"); // Set placeholder text
        recipientAccountField.setMinSize(200, 30); // Set minimum size for the field

        Button confirmTransferButton = new Button("Confirm Transfer"); // Create a button to confirm transfer
        confirmTransferButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // Set button style
        confirmTransferButton.setMinSize(150, 40);
        

        Button backButton = new Button("Back"); // Create a back button
        backButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;"); // Set button style
        backButton.setMinSize(150, 40);

        // Action for confirm transfer button
        confirmTransferButton.setOnAction(e -> {
            String amountStr = amountField.getText(); // Get amount from field
            String recipientAccount = recipientAccountField.getText(); // Get recipient account from field

            if (amountStr.isEmpty() || recipientAccount.isEmpty()) { // Check for empty fields
                showAlert("Error", "Please fill in all fields."); // Show error alert
                return; // Exit method
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr); // Parse amount to double
            } catch (NumberFormatException ex) {
                showAlert("Error", "Please enter a valid amount."); // Show error alert
                return; // Exit method
            }

            if (amount <= balance) { // Check if sufficient balance
                if (checkAccountExists(recipientAccount)) { // Check if recipient account exists
                    // Deduct amount from sender's balance
                    balance -= amount; // Deduct amount from balance
                    transactionHistory.add("Transferred: $" + amount + " to account " + recipientAccount); // Add transaction to history
                    updateBalanceInDatabase(); // Update sender's balance in database

                    // Update recipient's balance
                    updateRecipientBalance(recipientAccount, amount); // Add amount to recipient's balance

                    showAlert("Success", "You have transferred: $" + amount + " to account " + recipientAccount); // Show success alert
                    primaryStage.setScene(mainMenuScene); // Return to main menu after transfer
                } else {
                    showAlert("Transfer Failed", "Recipient account number does not exist."); // Show error alert
                }
            } else {
                showAlert("Error", "Insufficient funds."); // Show error alert
            }
        });

        // Action for back button
        backButton.setOnAction(e -> primaryStage.setScene(mainMenuScene)); // Go back to main menu

        transferLayout.getChildren().addAll(amountField, recipientAccountField, confirmTransferButton, backButton); // Add components to layout
        Scene transferScene = new Scene(transferLayout, 600, 400); // Create scene for transfer layout
        primaryStage.setScene(transferScene); // Set the scene to the primary stage
    }

    private void updateRecipientBalance(String recipientAccount, double amount) { // Method to update recipient's balance
        String query = "UPDATE Users SET balance = balance + ? WHERE account_number = ?"; // SQL query to update recipient's balance
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setDouble(1, amount); // Set amount to add
            pstmt.setString(2, recipientAccount); // Set recipient account number
            pstmt.executeUpdate(); // Execute update
        } catch (SQLException e) {
            showAlert("Error", "Failed to update recipient's balance."); // Show error alert
            e.printStackTrace(); // Print stack trace on error
        }
    }

    private boolean checkAccountExists(String accountNumber) { // Method to check if account exists
        String query = "SELECT COUNT(*) FROM Users WHERE account_number = ?"; // SQL query to check account existence
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setString(1, accountNumber); // Set account number parameter
            ResultSet rs = pstmt.executeQuery(); // Execute query
            if (rs.next()) { // If result exists
                return rs.getInt(1) > 0; // Return true if count is greater than 0
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Print stack trace on error
        }
        return false; // Account does not exist
    }

    private void changePin() { // Method to change the user's PIN
        VBox changePinLayout = new VBox(10); // Create a vertical box layout with spacing
        changePinLayout.setAlignment(javafx.geometry.Pos.CENTER); // Center the VBox
        changePinLayout.setStyle("-fx-padding: 20; -fx-background-color: white;"); // Set background color and padding

        PasswordField currentPinField = new PasswordField(); // Create a password field for current PIN
        currentPinField.setPromptText("Current PIN"); // Set placeholder text
        currentPinField.setMinSize(200, 30); // Set minimum size for the field

        PasswordField newPinField = new PasswordField(); // Create a password field for new PIN
        newPinField.setPromptText("New PIN"); // Set placeholder text
        newPinField.setMinSize(200, 30); // Set minimum size for the field

        Button confirmChangeButton = new Button("Change PIN"); // Create a button to confirm PIN change
        confirmChangeButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // Set button style
        Button cancelButton = new Button("Cancel"); // Create a back button
        cancelButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;"); // Set button style
        confirmChangeButton.setMinSize(150, 40);
        cancelButton.setMinSize(150, 40);

        // Action for confirm change button
        confirmChangeButton.setOnAction(e -> {
            String currentPin = currentPinField.getText(); // Get current PIN from field
            String newPin = newPinField.getText(); // Get new PIN from field

            if (currentPin.isEmpty() || newPin.isEmpty()) { // Check for empty fields
                showAlert("Error", "Please fill in all fields."); // Show error alert
                return; // Exit method
            }

            if (authenticate(currentUserId, currentPin)) { // Check if current PIN is correct
                if (newPin.length() >= 4) { // Check if new PIN is at least 4 digits
                    updatePinInDatabase(newPin); // Update the PIN in the database
                    showAlert("Success", "Your PIN has been changed successfully."); // Show success alert
                    primaryStage.setScene(mainMenuScene); // Return to main menu after change
                } else {
                    showAlert("Error", "New PIN must be at least 4 digits."); // Show error alert
                }
            } else {
                showAlert("Error", "Current PIN is incorrect."); // Show error alert
            }
        });

        // Action for cancel button
        cancelButton.setOnAction(e -> primaryStage.setScene(mainMenuScene)); // Go back to main menu

        changePinLayout.getChildren().addAll(currentPinField, newPinField, confirmChangeButton, cancelButton); // Add components to layout
        Scene changePinScene = new Scene(changePinLayout, 600, 400); // Create scene for change PIN layout
        primaryStage.setScene(changePinScene); // Set the scene to the primary stage
    }

    private boolean authenticate(int userId, String pin) { // Overloaded authenticate method to check current PIN
        String query = "SELECT COUNT(*) FROM Users WHERE user_id = ? AND pin = ?"; // SQL query
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setInt(1, userId); // Set user ID parameter
            pstmt.setString(2, pin); // Set PIN parameter
            ResultSet rs = pstmt.executeQuery(); // Execute query
            if (rs.next()) { // If result exists
                return rs.getInt(1) > 0; // Return true if count is greater than 0
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Print stack trace on error
        }
        return false; // Authentication failed
    }

    private void updatePinInDatabase(String newPin) { // Method to update the user's PIN in the database
        String query = "UPDATE Users SET pin = ? WHERE user_id = ?"; // SQL query to update PIN
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setString(1, newPin); // Set new PIN parameter
            pstmt.setInt(2, currentUserId); // Set user ID parameter
            pstmt.executeUpdate(); // Execute update
        } catch (SQLException e) {
            showAlert("Error", "Failed to change PIN."); // Show error alert
            e.printStackTrace(); // Print stack trace on error
        }
    }

    private void showTransactionHistory() { // Method to show transaction history
        StringBuilder history = new StringBuilder("Transaction History:\n"); // Create string builder for history
        for (String transaction : transactionHistory) { // Iterate through transaction history
            history.append(transaction).append("\n"); // Append each transaction to history
        }
        showAlert("Transaction History", history.toString()); // Show history alert
    }

    private void updateBalanceInDatabase() { // Method to update balance in database
        String query = "UPDATE Users SET balance = ? WHERE user_id = ?"; // SQL query to update balance
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setDouble(1, balance); // Set balance parameter
            pstmt.setInt(2, currentUserId); // Set user ID parameter
            pstmt.executeUpdate(); // Execute update
        } catch (SQLException e) {
            e.printStackTrace(); // Print stack trace on error
        }
    }

    private void addUser(String accountNumber, String pin, String initialBalanceStr) { // Method to add a new user
        accountNumber = accountNumber.trim(); // Trim whitespace from account number
        if (accountNumber.isEmpty() || pin.isEmpty() || initialBalanceStr.isEmpty()) { // Check for empty fields
            showAlert("Error", "All fields must be filled."); // Show error alert
            return; // Exit method
        }

        double initialBalance; // Variable for initial balance
        try {
            initialBalance = Double.parseDouble(initialBalanceStr); // Parse initial balance
        } catch (NumberFormatException e) {
            showAlert("Error", "Initial balance must be a valid number."); // Show error alert
            return; // Exit method
        }

        String query = "INSERT INTO Users (account_number, pin, balance) VALUES (?, ?, ?)"; // SQL query to insert user
        try (PreparedStatement pstmt = connection.prepareStatement(query)) { // Prepare statement
            pstmt.setString(1, accountNumber); // Set account number parameter
            pstmt.setString(2, pin); // Set PIN parameter
            pstmt.setDouble(3, initialBalance); // Set initial balance parameter
            pstmt.executeUpdate(); // Execute update
            showAlert("Success", "User added successfully!"); // Show success alert
        } catch (SQLException e) {
            showAlert("Error", "User could not be added. Account number may already exist."); // Show error alert
            e.printStackTrace(); // Print stack trace on error
        }
    }

    private void showAlert(String title, String message) { // Method to show alerts
        Alert alert = new Alert(Alert.AlertType.INFORMATION); // Create alert
        alert.setTitle(title); // Set alert title
        alert.setHeaderText(null); // No header text
        alert.setContentText(message); // Set content text
        alert.showAndWait(); // Show alert and wait for response
    }

    private void applyStyles(Pane pane) { // Method to apply styles to panes
        // General styles
        pane.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 14px;"); // Set font family and size

        // Background color
        if (pane instanceof VBox) { // If pane is VBox
            pane.setStyle(pane.getStyle() + "-fx-background-color: #f0f8ff; -fx-padding: 20px; -fx-spacing: 10px;"); // Set background color and padding
        } else if (pane instanceof GridPane) { // If pane is GridPane
            pane.setStyle(pane.getStyle() + "-fx-background-color: #f0f8ff; -fx-padding: 20px; -fx-spacing: 10px;"); // Set background color and padding
        }
    }
}