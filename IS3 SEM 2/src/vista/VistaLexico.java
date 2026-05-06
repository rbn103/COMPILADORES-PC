package vista;

import controlador.ControladorLexico;

import javax.swing.*;
import java.awt.*;

public class VistaLexico extends JFrame {
    private JTextArea txtEditor;
    private JTextArea txtConsola;
    private JButton btnAnalizar;
    private ControladorLexico controlador;

    public VistaLexico() {
        initComponents();
        controlador = new ControladorLexico(this);
    }

    private void initComponents() {
        setTitle("Analizador Léxico - MVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Panel superior con editor y botón
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));

        txtEditor = new JTextArea(15, 40);
        txtEditor.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollEditor = new JScrollPane(txtEditor);
        scrollEditor.setBorder(BorderFactory.createTitledBorder("Editor de Código"));

        btnAnalizar = new JButton("Analizar");
        btnAnalizar.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBoton.add(btnAnalizar);

        panelSuperior.add(scrollEditor, BorderLayout.CENTER);
        panelSuperior.add(panelBoton, BorderLayout.EAST);

        // Panel inferior con consola
        txtConsola = new JTextArea(10, 50);
        txtConsola.setEditable(false);
        txtConsola.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollConsola = new JScrollPane(txtConsola);
        scrollConsola.setBorder(BorderFactory.createTitledBorder("Consola de Resultados"));

        // Layout principal
        add(panelSuperior, BorderLayout.CENTER);
        add(scrollConsola, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);

        // Configurar eventos
        btnAnalizar.addActionListener(e -> controlador.analizarCodigo());
    }

    public String getCodigo() {
        return txtEditor.getText();
    }

    public void setTextoConsola(String texto) {
        txtConsola.setText(texto);
    }

    public void limpiarConsola() {
        txtConsola.setText("");
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }
}