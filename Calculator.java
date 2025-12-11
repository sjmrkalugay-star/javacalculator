import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener, KeyListener {
    // Components
    private JTextField display;
    private JPanel buttonPanel;
    
    // Calculator logic variables
    private String operator;
    private double num1, num2, result;
    private boolean startNewNumber;
    
    public Calculator() {
        // Set up the frame
        setTitle("Calculator");
        setSize(400, 600);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 240, 240));
        
        // Initialize variables
        operator = "";
        num1 = 0;
        num2 = 0;
        result = 0;
        startNewNumber = true;
        
        // Create display
        display = new JTextField("0");
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 40));
        display.setPreferredSize(new Dimension(400, 100));
        display.setBackground(Color.WHITE);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH);
        
        // Create button panel
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Button labels
        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+",
            "C", "CE", "<-", "sqrt"
        };
        
        // Create and add buttons
        for (String label : buttons) {
            JButton btn = new JButton(label);
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.setFocusPainted(false);
            btn.addActionListener(this);
            
            // Color coding
            if (label.matches("[0-9.]")) {
                btn.setBackground(new Color(230, 230, 230));
            } else if (label.matches("[+\\-*/=]")) {
                btn.setBackground(new Color(255, 165, 0));
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(new Color(200, 200, 200));
            }
            
            buttonPanel.add(btn);
        }
        
        add(buttonPanel, BorderLayout.CENTER);
        
        // Add key listener to the frame
        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        
        setVisible(true);
    }
    
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        processInput(command);
    }
    
    // Helper method to format results
    private String formatResult(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        } else {
            // Limit to 4 decimal places
            return String.format("%.4f", value).replaceAll("0*$", "").replaceAll("\\.$", "");
        }
    }
    
    // KeyListener methods for keyboard input
    public void keyPressed(KeyEvent e) {
        char key = e.getKeyChar();
        int keyCode = e.getKeyCode();
        
        // Handle number keys
        if (Character.isDigit(key) || key == '.') {
            processInput(String.valueOf(key));
        }
        // Handle operator keys
        else if (key == '+' || key == '-' || key == '*' || key == '/') {
            processInput(String.valueOf(key));
        }
        // Handle Enter/Return for equals
        else if (keyCode == KeyEvent.VK_ENTER) {
            processInput("=");
        }
        // Handle Escape for clear
        else if (keyCode == KeyEvent.VK_ESCAPE) {
            processInput("C");
        }
        // Handle Backspace
        else if (keyCode == KeyEvent.VK_BACK_SPACE) {
            processInput("<-");
        }
        // Handle 's' for square root
        else if (key == 's' || key == 'S') {
            processInput("sqrt");
        }
    }
    
    public void keyReleased(KeyEvent e) {
        // Not used but required by KeyListener interface
    }
    
    public void keyTyped(KeyEvent e) {
        // Not used but required by KeyListener interface
    }
    
    // Helper method to process input from both buttons and keyboard
    private void processInput(String command) {
        try {
            // Number buttons and decimal point
            if (command.matches("[0-9.]")) {
                if (startNewNumber) {
                    display.setText(command);
                    startNewNumber = false;
                } else {
                    if (command.equals(".") && display.getText().contains(".")) {
                        return; // Prevent multiple decimal points
                    }
                    display.setText(display.getText() + command);
                }
            }
            // Operator buttons
            else if (command.matches("[+\\-*/]")) {
                num1 = Double.parseDouble(display.getText());
                operator = command;
                startNewNumber = true;
            }
            // Equals button
            else if (command.equals("=")) {
                num2 = Double.parseDouble(display.getText());
                
                switch (operator) {
                    case "+":
                        result = num1 + num2;
                        break;
                    case "-":
                        result = num1 - num2;
                        break;
                    case "*":
                        result = num1 * num2;
                        break;
                    case "/":
                        if (num2 != 0) {
                            result = num1 / num2;
                        } else {
                            display.setText("Error");
                            startNewNumber = true;
                            return;
                        }
                        break;
                }
                
                display.setText(formatResult(result));
                startNewNumber = true;
            }
            // Clear button
            else if (command.equals("C")) {
                display.setText("0");
                num1 = 0;
                num2 = 0;
                operator = "";
                startNewNumber = true;
            }
            // Clear Entry button
            else if (command.equals("CE")) {
                display.setText("0");
                startNewNumber = true;
            }
            // Backspace button
            else if (command.equals("<-")) {
                String currentText = display.getText();
                if (currentText.length() > 1) {
                    display.setText(currentText.substring(0, currentText.length() - 1));
                } else {
                    display.setText("0");
                    startNewNumber = true;
                }
            }
            // Square root button
            else if (command.equals("sqrt")) {
                double value = Double.parseDouble(display.getText());
                if (value >= 0) {
                    result = Math.sqrt(value);
                    display.setText(formatResult(result));
                } else {
                    display.setText("Error");
                }
                startNewNumber = true;
            }
        } catch (NumberFormatException ex) {
            display.setText("Error");
            startNewNumber = true;
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Calculator();
            }
        });
    }
}