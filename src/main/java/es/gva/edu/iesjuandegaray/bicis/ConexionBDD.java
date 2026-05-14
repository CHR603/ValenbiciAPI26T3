package es.gva.edu.iesjuandegaray.bicis;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JTextArea;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class ConexionBDD extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textField;
    private JLabel lblNewLabel_2;

    // Conexion MySQL
    private static Connection con;
    
    private static DatosJSon dJSon;
    private static int numEst = 3;

    private static final String driver = "com.mysql.cj.jdbc.Driver";
    private static final String user = "root";
    private static final String pass = "administrador";
    private static final String url = "jdbc:mysql://localhost:3306/valenbicibd";

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ConexionBDD frame = new ConexionBDD();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public ConexionBDD() {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 450, 300);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNewLabel_1 = new JLabel("Introduce número estaciones a consultar:");
        lblNewLabel_1.setBounds(33, 10, 320, 20);
        contentPane.add(lblNewLabel_1);

        textField = new JTextField();
        textField.setBounds(272, 11, 96, 18);
        contentPane.add(textField);
        textField.setColumns(10);

        JTextArea textArea = new JTextArea();

        JScrollPane scrollPane = new JScrollPane(textArea);

        scrollPane.setBounds(178, 61, 230, 102);

        contentPane.add(scrollPane);

        JButton btnDatos = new JButton("Datos");
        btnDatos.setBounds(33, 35, 84, 20);
        contentPane.add(btnDatos);

        JButton btnConectar = new JButton("Conectar");
        btnConectar.setBounds(33, 169, 100, 25);
        contentPane.add(btnConectar);

        JButton btnAñadir = new JButton("Añadir a BDD");
        btnAñadir.setBounds(33, 207, 110, 20);
        contentPane.add(btnAñadir);

        JButton btnCerrar = new JButton("Cerrar conexión");
        btnCerrar.setBounds(193, 233, 133, 20);
        contentPane.add(btnCerrar);

        JLabel lblNewLabel = new JLabel("Obtener datos estaciones:");
        lblNewLabel.setBounds(168, 39, 160, 20);
        contentPane.add(lblNewLabel);

        lblNewLabel_2 = new JLabel("Estado conexión:");
        lblNewLabel_2.setBounds(153, 173, 200, 12);
        contentPane.add(lblNewLabel_2);

        JLabel lblNewLabel_3 = new JLabel("Primero Obtener Datos y Conectar");
        lblNewLabel_3.setBounds(153, 211, 250, 12);
        contentPane.add(lblNewLabel_3);

        // BOTÓN DATOS
        btnDatos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                try {

                    numEst = Integer.parseInt(textField.getText());

                    dJSon = new DatosJSon(numEst);

                    dJSon.mostrarDatos(numEst);

                    textArea.setText(dJSon.getDatos());

                } catch (Exception ex) {

                    textArea.setText("Error al obtener datos");
                }
            }
        });

        // BOTÓN CONECTAR
        btnConectar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                try {

                    Class.forName(driver);

                    con = DriverManager.getConnection(url, user, pass);

                   

                    lblNewLabel_2.setText("Estado conexión: CONECTADO");

                } catch (Exception ex) {

                    lblNewLabel_2.setText("Error conexión");
                    ex.printStackTrace();
                }
            }
        });

        // BOTÓN AÑADIR A BDD
        btnAñadir.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

            	try {

                    if (con == null) {
                        textArea.setText("Primero debes conectar a la BDD");
                        return;
                    }

                    String[] values = dJSon.getValues();

                    String sql = "INSERT INTO historico "
                            + "(estacion_id, direccion, bicis_disponibles, anclajes_libres, estado_operativo, fecha_registro, ubicación) "
                            + "VALUES (?, ?, ?, ?, ?, ?,ST_GeomFromText(?))";

                    for (int i = 0; i < values.length; i++) {

                        String[] v = values[i].split(",");

                        int estacionId = i + 1;

                        String direccion = v[0].replace("'", "").trim();
                        int bicis = Integer.parseInt(v[1].replace("'", "").trim());
                        int anclajes = Integer.parseInt(v[2].replace("'", "").trim());
                        double x = Double.parseDouble(v[3].replace("'", "").trim());
                        double y = Double.parseDouble(v[4].replace("'", "").trim());
                        String point = "POINT(" + x + " " + y + ")";

                        boolean estado = bicis > 0;
                        String fecha = java.time.LocalDateTime.now().toString();

                        PreparedStatement ps = con.prepareStatement(sql);

                        ps.setInt(1, estacionId);
                        ps.setString(2, direccion);
                        ps.setInt(3, bicis);
                        ps.setInt(4, anclajes);
                        ps.setBoolean(5, estado);
                        ps.setString(6, fecha);
                        ps.setString(7, point);

                        ps.executeUpdate();
                    }

                    textArea.append("\nDatos insertados correctamente");

                } catch (Exception ex) {

                    textArea.append("\nError insertando datos");
                    ex.printStackTrace();
                }
            }
        });

        // BOTÓN CERRAR CONEXIÓN
        btnCerrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                try {

                    if (con != null) {

                        con.close();

                        lblNewLabel_2.setText("Estado conexión: DESCONECTADO");
                    }

                } catch (SQLException ex) {

                    ex.printStackTrace();
                }
            }
        });
    }
}