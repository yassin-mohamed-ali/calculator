
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.script.ScriptEngineManager;
import javax.script.ScriptEngine;

public class Main {
    public static void main(String[] args) {
        boolean[] Clear_next = {false};
        String[] button_names = {"1","2","3","+","4","5","6","-","7","8","9","x","÷","0","del","="};
        JTextArea outputArea = new JTextArea();
        outputArea.setBounds(50, 50, 300, 150); 
        outputArea.setBackground(new Color(230, 230, 230)); 
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        JFrame frame = new JFrame("window name");
        frame.setSize(400, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        JLabel l1 = new JLabel("The calculator", SwingConstants.CENTER);
        l1.setBounds(150, 0, 100, 20);
        frame.add(l1);
        frame.add(outputArea);
        JPanel mainPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        mainPanel.setBounds(50, 250, 300, 300); // x, y, width, height
        for (int i = 0; i <= 15; i++) {
            int index = i;
            JButton button = new JButton(button_names[index]);
            mainPanel.add(button);
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    
                    if (Clear_next[0]) {
                        outputArea.setText("");
                        Clear_next[0] = false;
                    }
                    if (index != 14 && index != 15) {
                        outputArea.append(button_names[index]);
                    } else if (index == 14) {
                        outputArea.setText(outputArea.getText().substring(0, outputArea.getText().length() - 1));
                    } else {
                        ScriptEngine engine = new ScriptEngineManager().getEngineByName("JavaScript");
                        String text = outputArea.getText();
                        text = text.replace("x", "*");
                        text = text.replace("÷","/");
                        try {
                            double result = eval(text);
                            outputArea.setText(String.valueOf(result));
                            Clear_next[0] = true;

                            Clear_next[0] = true;
                        } catch (Exception error) {
                            outputArea.setText("something went wrong");
                            Clear_next[0] = true;
                        }
                    }
                }
            });
        }
        frame.add(mainPanel);

        frame.setVisible(true);
    }

 public static double eval(String expression) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm(); // addition
                    else if (eat('-')) x -= parseTerm(); // subtraction
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor(); // multiplication
                    else if (eat('/')) x /= parseFactor(); // division
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return +parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                return x;
            }
        }.parse();
    }
}