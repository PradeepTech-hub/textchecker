package com.project.plagiarism;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.*;

public class PlagiarismCheckerUI {

    // Dataset folder (place it in project root)
    static File datasetFolder = new File("dataset");

    public static void main(String[] args) {

        JFrame frame = new JFrame("Plagiarism Checker");
        frame.setSize(900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        // ---------------- Title ----------------
        JLabel titleLabel = new JLabel("Welcome to Plagiarism Checker", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(50, 120, 220));
        titleLabel.setForeground(Color.WHITE);
        frame.add(titleLabel, BorderLayout.NORTH);

        // ---------------- Text Area Section ----------------
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel textContainer = new JPanel(new BorderLayout());
        textContainer.setBorder(new LineBorder(Color.BLACK, 2));

        JTextArea textArea = new JTextArea(6, 40);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        textContainer.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton enterTextButton = new JButton("Enter Text");
        JButton uploadFileButton = new JButton("Upload File");
        JButton checkPlagiarismButton = new JButton("Check Plagiarism");

        buttonPanel.add(enterTextButton);
        buttonPanel.add(uploadFileButton);
        buttonPanel.add(checkPlagiarismButton);

        textPanel.add(textContainer, BorderLayout.CENTER);
        textPanel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(textPanel, BorderLayout.CENTER);

        // ---------------- Table Section ----------------
        String[] columns = {"Dataset File", "Matched Words", "Plagiarism %"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.BOLD, 14));
        table.setRowHeight(28);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setBackground(Color.LIGHT_GRAY);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(tableScrollPane, BorderLayout.SOUTH);

        // ---------------- Button Actions ----------------
        enterTextButton.addActionListener(e -> textArea.requestFocus());

        // Upload File
        uploadFileButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    textArea.setText("");
                    String line;
                    while ((line = br.readLine()) != null) {
                        textArea.append(line + " ");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Error reading file");
                }
            }
        });

        // Check Plagiarism
        checkPlagiarismButton.addActionListener(e -> {

            model.setRowCount(0);
            String inputText = textArea.getText().toLowerCase().trim();

            if (inputText.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter text or upload a file!",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!datasetFolder.exists()) {
                JOptionPane.showMessageDialog(frame,
                        "Dataset folder not found!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String[] inputWords = inputText.split("\\s+");

            for (File file : datasetFolder.listFiles()) {
                try {
                    String content = new String(
                            java.nio.file.Files.readAllBytes(file.toPath()))
                            .toLowerCase();

                    String[] dataWords = content.split("\\s+");
                    int matchCount = 0;

                    for (String w : inputWords) {
                        for (String dw : dataWords) {
                            if (w.equals(dw)) {
                                matchCount++;
                                break;
                            }
                        }
                    }

                    if (matchCount > 0) {
                        double percentage =
                                ((double) matchCount / inputWords.length) * 100;

                        model.addRow(new Object[]{
                                file.getName(),
                                matchCount,
                                String.format("%.2f %%", percentage)
                        });
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(frame,
                        "No plagiarism detected.",
                        "Result",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            textArea.setText("");
        });

        frame.setVisible(true);
    }
}
