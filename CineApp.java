import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class CineApp {
    private static final String URL  = "jdbc:mysql://127.0.0.1:3306/cineapp12?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "andre.76";

    private static JFrame mainFrame;
    private static JPanel cardPanel;
    private static CardLayout cardLayout;
    private static JTextArea currentResultArea;

    public static void main(String[] args) {
        // Verificar conexión primero
        try (Connection c = getConn()) {
            System.out.println("Conexión OK a cineapp12");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "No se pudo conectar a la base de datos: " + e.getMessage(), 
                "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Crear interfaz gráfica
        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        mainFrame = new JFrame("Sistema de Cine - CineApp");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1000, 700);
        mainFrame.setLocationRelativeTo(null);

        // Panel principal con CardLayout
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Crear los diferentes paneles
        cardPanel.add(createMainPanel(), "MAIN");
        cardPanel.add(createUsuariosPanel(), "USUARIOS");
        cardPanel.add(createPeliculasPanel(), "PELICULAS");
        cardPanel.add(createSalasPanel(), "SALAS");
        cardPanel.add(createFuncionesPanel(), "FUNCIONES");
        cardPanel.add(createVentasPanel(), "VENTAS");
        cardPanel.add(createReportesPanel(), "REPORTES");

        mainFrame.add(cardPanel);
        mainFrame.setVisible(true);
    }

    private static JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        // Header
        JLabel titleLabel = new JLabel("🎬 SISTEMA DE GESTIÓN DE CINE", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));

        // Panel de botones
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        buttonPanel.setBackground(new Color(240, 240, 240));

        String[] buttons = {
            "👥 Usuarios", "🎞️ Películas", "🏟️ Salas", 
            "📅 Funciones", "💰 Ventas", "📊 Reportes"
        };

        for (String buttonText : buttons) {
            JButton button = new JButton(buttonText);
            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.setBackground(new Color(70, 130, 180));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createRaisedBevelBorder());
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addActionListener(e -> {
                switch (buttonText) {
                    case "👥 Usuarios" -> cardLayout.show(cardPanel, "USUARIOS");
                    case "🎞️ Películas" -> cardLayout.show(cardPanel, "PELICULAS");
                    case "🏟️ Salas" -> cardLayout.show(cardPanel, "SALAS");
                    case "📅 Funciones" -> cardLayout.show(cardPanel, "FUNCIONES");
                    case "💰 Ventas" -> cardLayout.show(cardPanel, "VENTAS");
                    case "📊 Reportes" -> cardLayout.show(cardPanel, "REPORTES");
                }
            });

            buttonPanel.add(button);
        }

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel createUsuariosPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        // Header
        JPanel headerPanel = createHeaderPanel("👥 GESTIÓN DE USUARIOS");

        // Panel de controles
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(220, 220, 220));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton crearBtn = new JButton("➕ Crear Usuario");
        JButton listarBtn = new JButton("📋 Listar Usuarios");
        JButton actualizarBtn = new JButton("✏️ Actualizar Email");
        JButton eliminarBtn = new JButton("🗑️ Eliminar Usuario");

        controlPanel.add(crearBtn);
        controlPanel.add(listarBtn);
        controlPanel.add(actualizarBtn);
        controlPanel.add(eliminarBtn);

        // Área de resultados
        JTextArea resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        currentResultArea = resultArea;

        // Acciones de los botones
        crearBtn.addActionListener(e -> crearUsuarioInterfaz(resultArea));
        listarBtn.addActionListener(e -> listarUsuarios(resultArea));
        actualizarBtn.addActionListener(e -> actualizarEmailInterfaz(resultArea));
        eliminarBtn.addActionListener(e -> eliminarUsuarioInterfaz(resultArea));

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createPeliculasPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        // Header
        JPanel headerPanel = createHeaderPanel("🎞️ GESTIÓN DE PELÍCULAS");

        // Panel de controles
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(220, 220, 220));

        JButton crearBtn = new JButton("➕ Crear Película");
        JButton listarBtn = new JButton("📋 Listar Películas");
        JButton actualizarBtn = new JButton("✏️ Actualizar Título");
        JButton eliminarBtn = new JButton("🗑️ Eliminar Película");

        controlPanel.add(crearBtn);
        controlPanel.add(listarBtn);
        controlPanel.add(actualizarBtn);
        controlPanel.add(eliminarBtn);

        // Área de resultados
        JTextArea resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        currentResultArea = resultArea;

        // Acciones
        crearBtn.addActionListener(e -> crearPeliculaInterfaz(resultArea));
        listarBtn.addActionListener(e -> listarPeliculas(resultArea));
        actualizarBtn.addActionListener(e -> actualizarPeliculaInterfaz(resultArea));
        eliminarBtn.addActionListener(e -> eliminarPeliculaInterfaz(resultArea));

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createSalasPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        JPanel headerPanel = createHeaderPanel("🏟️ GESTIÓN DE SALAS");

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(220, 220, 220));

        JButton crearBtn = new JButton("➕ Crear Sala");
        JButton listarBtn = new JButton("📋 Listar Salas");
        JButton actualizarBtn = new JButton("✏️ Actualizar Nombre");
        JButton eliminarBtn = new JButton("🗑️ Eliminar Sala");

        controlPanel.add(crearBtn);
        controlPanel.add(listarBtn);
        controlPanel.add(actualizarBtn);
        controlPanel.add(eliminarBtn);

        JTextArea resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        currentResultArea = resultArea;

        crearBtn.addActionListener(e -> crearSalaInterfaz(resultArea));
        listarBtn.addActionListener(e -> listarSalas(resultArea));
        actualizarBtn.addActionListener(e -> actualizarSalaInterfaz(resultArea));
        eliminarBtn.addActionListener(e -> eliminarSalaInterfaz(resultArea));

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createFuncionesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        JPanel headerPanel = createHeaderPanel("📅 GESTIÓN DE FUNCIONES");

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(220, 220, 220));

        JButton crearBtn = new JButton("➕ Crear Función");
        JButton listarBtn = new JButton("📋 Listar Funciones");
        JButton actualizarBtn = new JButton("💰 Actualizar Precio");
        JButton eliminarBtn = new JButton("🗑️ Eliminar Función");

        controlPanel.add(crearBtn);
        controlPanel.add(listarBtn);
        controlPanel.add(actualizarBtn);
        controlPanel.add(eliminarBtn);

        JTextArea resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        currentResultArea = resultArea;

        crearBtn.addActionListener(e -> crearFuncionInterfaz(resultArea));
        listarBtn.addActionListener(e -> listarFunciones(resultArea));
        actualizarBtn.addActionListener(e -> actualizarFuncionInterfaz(resultArea));
        eliminarBtn.addActionListener(e -> eliminarFuncionInterfaz(resultArea));

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createVentasPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        JPanel headerPanel = createHeaderPanel("💰 GESTIÓN DE VENTAS/COMPRAS");

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(220, 220, 220));

        JButton crearBtn = new JButton("🛒 Nueva Venta");
        JButton listarBtn = new JButton("📋 Listar Compras");
        JButton buscarBtn = new JButton("🔍 Buscar Compra");
        JButton disponibilidadBtn = new JButton("🎫 Disponibilidad");

        controlPanel.add(crearBtn);
        controlPanel.add(listarBtn);
        controlPanel.add(buscarBtn);
        controlPanel.add(disponibilidadBtn);

        JTextArea resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        currentResultArea = resultArea;

        crearBtn.addActionListener(e -> crearVentaInterfaz(resultArea));
        listarBtn.addActionListener(e -> listarCompras(resultArea));
        buscarBtn.addActionListener(e -> buscarCompraPorIdInterfaz(resultArea));
        disponibilidadBtn.addActionListener(e -> mostrarDisponibilidad(resultArea));

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createReportesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 240, 240));

        JPanel headerPanel = createHeaderPanel("📊 REPORTES Y ESTADÍSTICAS");

        JPanel controlPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        controlPanel.setBackground(new Color(220, 220, 220));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] reportes = {
            "📅 Ventas Diarias", "👥 Clientes Frecuentes", 
            "📊 Clientes por Trimestre", "🎬 Recaudación por Película",
            "💵 Ventas por Día", "🏆 Top Películas"
        };

        for (String reporte : reportes) {
            JButton btn = new JButton(reporte);
            btn.setFont(new Font("Arial", Font.PLAIN, 14));
            btn.addActionListener(e -> ejecutarReporte(reporte));
            controlPanel.add(btn);
        }

        JTextArea resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        currentResultArea = resultArea;

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private static JPanel createHeaderPanel(String title) {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JButton backButton = new JButton("← Volver al Menú");
        backButton.addActionListener(e -> cardLayout.show(cardPanel, "MAIN"));

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(backButton, BorderLayout.EAST);

        return headerPanel;
    }

    // ======================================================
    // MÉTODOS DE CONEXIÓN Y UTILIDADES
    // ======================================================

    private static Connection getConn() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static boolean isValidDate(String dateStr) {
        try {
            Date.valueOf(dateStr);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static boolean isValidDateTime(String dateTimeStr) {
        try {
            Timestamp.valueOf(dateTimeStr);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // ======================================================
    // MÉTODOS DE USUARIOS (Interfaz Gráfica)
    // ======================================================

    private static void crearUsuarioInterfaz(JTextArea resultArea) {
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nombreField = new JTextField();
        JTextField apPatField = new JTextField();
        JTextField apMatField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField telField = new JTextField();
        JPasswordField passField = new JPasswordField();

        panel.add(new JLabel("Nombre:"));
        panel.add(nombreField);
        panel.add(new JLabel("Apellido Paterno:"));
        panel.add(apPatField);
        panel.add(new JLabel("Apellido Materno:"));
        panel.add(apMatField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Teléfono:"));
        panel.add(telField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        int result = JOptionPane.showConfirmDialog(mainFrame, panel, 
            "Crear Usuario", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            if (nombreField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty() || 
                apPatField.getText().trim().isEmpty() || passField.getPassword().length == 0) {
                JOptionPane.showMessageDialog(mainFrame, "Los campos Nombre, Apellido Paterno, Email y Password son obligatorios.");
                return;
            }

            crearUsuarioPA(
                nombreField.getText().trim(),
                apPatField.getText().trim(),
                apMatField.getText().trim(),
                emailField.getText().trim(),
                telField.getText().trim(),
                new String(passField.getPassword()),
                resultArea
            );
        }
    }

    private static void crearUsuarioPA(String nombre, String apPat, String apMat, 
                                     String email, String tel, String pass, JTextArea resultArea) {
        String call = "{CALL agregar_usuario(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection c = getConn();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setString(1, nombre);
            cs.setString(2, apPat);
            cs.setString(3, apMat);
            cs.setString(4, email);
            cs.setString(5, tel);
            cs.setString(6, pass);
            cs.registerOutParameter(7, Types.VARCHAR);
            cs.execute();
            resultArea.setText("Respuesta: " + cs.getString(7));
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void listarUsuarios(JTextArea resultArea) {
        String sql = "SELECT id_usuario, nombre, ap_paterno, ap_materno, email, telefono, fecha_registro " +
                     "FROM usuarios ORDER BY fecha_registro DESC";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== LISTA DE USUARIOS ===\n\n");
            sb.append("ID | Nombre completo | Email | Teléfono | Fecha Registro\n");
            sb.append("------------------------------------------------------------\n");
            
            while (rs.next()) {
                String apMat = rs.getString("ap_materno");
                sb.append(String.format("%d | %s %s %s | %s | %s | %s%n",
                        rs.getLong("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("ap_paterno"),
                        (apMat == null ? "" : apMat),
                        rs.getString("email"),
                        rs.getString("telefono"),
                        rs.getTimestamp("fecha_registro")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void actualizarEmailInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de usuario:");
        if (id == null || id.trim().isEmpty()) return;
        
        String nuevoEmail = JOptionPane.showInputDialog("Nuevo email:");
        if (nuevoEmail == null || nuevoEmail.trim().isEmpty()) return;
        
        try {
            String sql = "UPDATE usuarios SET email = ? WHERE id_usuario = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, nuevoEmail.trim());
                ps.setLong(2, Long.parseLong(id.trim()));
                int updated = ps.executeUpdate();
                resultArea.setText("Usuarios actualizados: " + updated);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void eliminarUsuarioInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de usuario a eliminar:");
        if (id == null || id.trim().isEmpty()) return;
        
        try {
            String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, Long.parseLong(id.trim()));
                int deleted = ps.executeUpdate();
                resultArea.setText("Usuarios eliminados: " + deleted);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    // ======================================================
    // MÉTODOS DE PELÍCULAS (Interfaz Gráfica)
    // ======================================================

    private static void crearPeliculaInterfaz(JTextArea resultArea) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField tituloField = new JTextField();
        JTextField directorField = new JTextField();
        JTextField fechaField = new JTextField();
        JTextField clasificacionField = new JTextField();
        
        // Agregar placeholders
        fechaField.setText("YYYY-MM-DD");
        
        panel.add(new JLabel("Título:"));
        panel.add(tituloField);
        panel.add(new JLabel("Director:"));
        panel.add(directorField);
        panel.add(new JLabel("Fecha Estreno (YYYY-MM-DD):"));
        panel.add(fechaField);
        panel.add(new JLabel("Clasificación:"));
        panel.add(clasificacionField);
        
        int result = JOptionPane.showConfirmDialog(mainFrame, panel, "Crear Película", 
            JOptionPane.OK_CANCEL_OPTION);
            
        if (result == JOptionPane.OK_OPTION) {
            if (tituloField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "El campo Título es obligatorio.");
                return;
            }
            
            if (!isValidDate(fechaField.getText().trim())) {
                JOptionPane.showMessageDialog(mainFrame, "Formato de fecha inválido. Use YYYY-MM-DD");
                return;
            }
            
            String sql = "INSERT INTO peliculas(titulo, director, fecha_estreno, clasificacion) VALUES (?,?,?,?)";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, tituloField.getText().trim());
                ps.setString(2, directorField.getText().trim());
                ps.setDate(3, Date.valueOf(fechaField.getText().trim()));
                ps.setString(4, clasificacionField.getText().trim());
                int inserted = ps.executeUpdate();
                resultArea.setText("Películas insertadas: " + inserted);
            } catch (SQLException e) {
                resultArea.setText("Error: " + e.getMessage());
            }
        }
    }

    private static void listarPeliculas(JTextArea resultArea) {
        String sql = "SELECT id_pelicula, titulo, director, fecha_estreno, clasificacion FROM peliculas ORDER BY fecha_estreno DESC";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== LISTA DE PELÍCULAS ===\n\n");
            sb.append("ID | Título | Director | Estreno | Clasificación\n");
            sb.append("--------------------------------------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%d | %s | %s | %s | %s%n",
                        rs.getLong("id_pelicula"),
                        rs.getString("titulo"),
                        rs.getString("director"),
                        rs.getDate("fecha_estreno"),
                        rs.getString("clasificacion")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void actualizarPeliculaInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de película:");
        if (id == null || id.trim().isEmpty()) return;
        
        String nuevoTitulo = JOptionPane.showInputDialog("Nuevo título:");
        if (nuevoTitulo == null || nuevoTitulo.trim().isEmpty()) return;
        
        try {
            String sql = "UPDATE peliculas SET titulo = ? WHERE id_pelicula = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, nuevoTitulo.trim());
                ps.setLong(2, Long.parseLong(id.trim()));
                int updated = ps.executeUpdate();
                resultArea.setText("Películas actualizadas: " + updated);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void eliminarPeliculaInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de película a eliminar:");
        if (id == null || id.trim().isEmpty()) return;
        
        try {
            String sql = "DELETE FROM peliculas WHERE id_pelicula = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, Long.parseLong(id.trim()));
                int deleted = ps.executeUpdate();
                resultArea.setText("Películas eliminadas: " + deleted);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    // ======================================================
    // MÉTODOS DE SALAS (Interfaz Gráfica)
    // ======================================================

    private static void crearSalaInterfaz(JTextArea resultArea) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField nombreField = new JTextField();
        JTextField capacidadField = new JTextField();
        
        panel.add(new JLabel("Nombre de sala:"));
        panel.add(nombreField);
        panel.add(new JLabel("Capacidad:"));
        panel.add(capacidadField);
        
        int result = JOptionPane.showConfirmDialog(mainFrame, panel, "Crear Sala", 
            JOptionPane.OK_CANCEL_OPTION);
            
        if (result == JOptionPane.OK_OPTION) {
            if (nombreField.getText().trim().isEmpty() || capacidadField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Todos los campos son obligatorios.");
                return;
            }
            
            try {
                String sql = "INSERT INTO salas(nombre, capacidad) VALUES (?, ?)";
                try (Connection c = getConn();
                     PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, nombreField.getText().trim());
                    ps.setInt(2, Integer.parseInt(capacidadField.getText().trim()));
                    int inserted = ps.executeUpdate();
                    resultArea.setText("Salas insertadas: " + inserted);
                }
            } catch (SQLException | NumberFormatException e) {
                resultArea.setText("Error: " + e.getMessage());
            }
        }
    }

    private static void listarSalas(JTextArea resultArea) {
        String sql = "SELECT id_sala, nombre, capacidad FROM salas ORDER BY id_sala";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== LISTA DE SALAS ===\n\n");
            sb.append("ID | Nombre | Capacidad\n");
            sb.append("-------------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%d | %s | %d%n",
                        rs.getLong("id_sala"),
                        rs.getString("nombre"),
                        rs.getInt("capacidad")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void actualizarSalaInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de sala:");
        if (id == null || id.trim().isEmpty()) return;
        
        String nuevoNombre = JOptionPane.showInputDialog("Nuevo nombre:");
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) return;
        
        try {
            String sql = "UPDATE salas SET nombre = ? WHERE id_sala = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, nuevoNombre.trim());
                ps.setLong(2, Long.parseLong(id.trim()));
                int updated = ps.executeUpdate();
                resultArea.setText("Salas actualizadas: " + updated);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void eliminarSalaInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de sala a eliminar:");
        if (id == null || id.trim().isEmpty()) return;
        
        try {
            String sql = "DELETE FROM salas WHERE id_sala = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, Long.parseLong(id.trim()));
                int deleted = ps.executeUpdate();
                resultArea.setText("Salas eliminadas: " + deleted);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    // ======================================================
    // MÉTODOS DE FUNCIONES (Interfaz Gráfica)
    // ======================================================

    private static void crearFuncionInterfaz(JTextArea resultArea) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField idPeliculaField = new JTextField();
        JTextField idSalaField = new JTextField();
        JTextField fechaField = new JTextField();
        JTextField precioField = new JTextField();
        
        // Agregar placeholders
        fechaField.setText("YYYY-MM-DD HH:MM:SS");
        
        panel.add(new JLabel("ID Película:"));
        panel.add(idPeliculaField);
        panel.add(new JLabel("ID Sala:"));
        panel.add(idSalaField);
        panel.add(new JLabel("Fecha y hora (YYYY-MM-DD HH:MM:SS):"));
        panel.add(fechaField);
        panel.add(new JLabel("Precio:"));
        panel.add(precioField);
        
        int result = JOptionPane.showConfirmDialog(mainFrame, panel, "Crear Función", 
            JOptionPane.OK_CANCEL_OPTION);
            
        if (result == JOptionPane.OK_OPTION) {
            if (idPeliculaField.getText().trim().isEmpty() || idSalaField.getText().trim().isEmpty() ||
                fechaField.getText().trim().isEmpty() || precioField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Todos los campos son obligatorios.");
                return;
            }
            
            if (!isValidDateTime(fechaField.getText().trim())) {
                JOptionPane.showMessageDialog(mainFrame, "Formato de fecha/hora inválido. Use YYYY-MM-DD HH:MM:SS");
                return;
            }
            
            try {
                String sql = "INSERT INTO funciones(id_pelicula, id_sala, fecha, precio) VALUES (?,?,?,?)";
                try (Connection c = getConn();
                     PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, Integer.parseInt(idPeliculaField.getText().trim()));
                    ps.setInt(2, Integer.parseInt(idSalaField.getText().trim()));
                    ps.setTimestamp(3, Timestamp.valueOf(fechaField.getText().trim()));
                    ps.setDouble(4, Double.parseDouble(precioField.getText().trim()));
                    int inserted = ps.executeUpdate();
                    resultArea.setText("Funciones insertadas: " + inserted);
                }
            } catch (SQLException | NumberFormatException e) {
                resultArea.setText("Error: " + e.getMessage());
            }
        }
    }

    private static void listarFunciones(JTextArea resultArea) {
        String sql = "SELECT f.id_funcion, p.titulo, s.nombre AS sala, f.fecha, f.precio " +
                     "FROM funciones f " +
                     "JOIN peliculas p ON p.id_pelicula = f.id_pelicula " +
                     "JOIN salas s ON s.id_sala = f.id_sala " +
                     "ORDER BY f.fecha DESC";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== LISTA DE FUNCIONES ===\n\n");
            sb.append("ID | Película | Sala | Fecha | Precio\n");
            sb.append("---------------------------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%d | %s | %s | %s | $%.2f%n",
                        rs.getLong("id_funcion"),
                        rs.getString("titulo"),
                        rs.getString("sala"),
                        rs.getTimestamp("fecha"),
                        rs.getDouble("precio")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void actualizarFuncionInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de función:");
        if (id == null || id.trim().isEmpty()) return;
        
        String nuevoPrecio = JOptionPane.showInputDialog("Nuevo precio:");
        if (nuevoPrecio == null || nuevoPrecio.trim().isEmpty()) return;
        
        try {
            String sql = "UPDATE funciones SET precio = ? WHERE id_funcion = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setDouble(1, Double.parseDouble(nuevoPrecio.trim()));
                ps.setLong(2, Long.parseLong(id.trim()));
                int updated = ps.executeUpdate();
                resultArea.setText("Funciones actualizadas: " + updated);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void eliminarFuncionInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de función a eliminar:");
        if (id == null || id.trim().isEmpty()) return;
        
        try {
            String sql = "DELETE FROM funciones WHERE id_funcion = ?";
            try (Connection c = getConn();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, Long.parseLong(id.trim()));
                int deleted = ps.executeUpdate();
                resultArea.setText("Funciones eliminadas: " + deleted);
            }
        } catch (SQLException | NumberFormatException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    // ======================================================
    // MÉTODOS DE VENTAS (Interfaz Gráfica)
    // ======================================================

    private static void crearVentaInterfaz(JTextArea resultArea) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField idFuncionField = new JTextField();
        JTextField idUsuarioField = new JTextField();
        JTextField cantidadField = new JTextField();
        JComboBox<String> canalCombo = new JComboBox<>(new String[]{"web", "app", "taquilla"});
        
        panel.add(new JLabel("ID Función:"));
        panel.add(idFuncionField);
        panel.add(new JLabel("ID Usuario:"));
        panel.add(idUsuarioField);
        panel.add(new JLabel("Cantidad de boletos:"));
        panel.add(cantidadField);
        panel.add(new JLabel("Canal:"));
        panel.add(canalCombo);
        
        int result = JOptionPane.showConfirmDialog(mainFrame, panel, "Nueva Venta", 
            JOptionPane.OK_CANCEL_OPTION);
            
        if (result == JOptionPane.OK_OPTION) {
            if (idFuncionField.getText().trim().isEmpty() || idUsuarioField.getText().trim().isEmpty() ||
                cantidadField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Todos los campos son obligatorios.");
                return;
            }
            
            try {
                crearVenta(
                    Long.parseLong(idFuncionField.getText().trim()),
                    Long.parseLong(idUsuarioField.getText().trim()),
                    Integer.parseInt(cantidadField.getText().trim()),
                    (String) canalCombo.getSelectedItem(),
                    resultArea
                );
            } catch (NumberFormatException e) {
                resultArea.setText("Error: Los IDs y cantidad deben ser números válidos.");
            }
        }
    }

    private static void crearVenta(long idFuncion, long idUsuario, int cantidad, String canal, JTextArea resultArea) {
        String sqlPrecio = "SELECT precio FROM funciones WHERE id_funcion = ?";
        try (Connection c = getConn();
             PreparedStatement psPrecio = c.prepareStatement(sqlPrecio)) {
            
            psPrecio.setLong(1, idFuncion);
            ResultSet rs = psPrecio.executeQuery();
            
            if (!rs.next()) {
                resultArea.setText("Error: Función no encontrada");
                return;
            }
            
            double precioUnitario = rs.getDouble("precio");
            double total = precioUnitario * cantidad;
            
            String sql = "INSERT INTO compras(id_funcion, id_usuario, cantidad, total, canal, fecha_compra) " +
                        "VALUES (?, ?, ?, ?, ?, NOW())";
            
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, idFuncion);
                ps.setLong(2, idUsuario);
                ps.setInt(3, cantidad);
                ps.setDouble(4, total);
                ps.setString(5, canal);
                
                int affectedRows = ps.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            long idCompra = generatedKeys.getLong(1);
                            resultArea.setText("✅ Compra registrada exitosamente!\n" +
                                "ID de compra: " + idCompra + "\n" +
                                String.format("Total: $%.2f", total));
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            resultArea.setText("Error al crear venta: " + e.getMessage());
        }
    }

    private static void listarCompras(JTextArea resultArea) {
        String sql = "SELECT c.id_compra, u.nombre as cliente, p.titulo as pelicula, " +
                    "s.nombre as sala, c.cantidad, c.total, c.canal, c.fecha_compra " +
                    "FROM compras c " +
                    "JOIN usuarios u ON u.id_usuario = c.id_usuario " +
                    "JOIN funciones f ON f.id_funcion = c.id_funcion " +
                    "JOIN peliculas p ON p.id_pelicula = f.id_pelicula " +
                    "JOIN salas s ON s.id_sala = f.id_sala " +
                    "ORDER BY c.fecha_compra DESC";
        
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== LISTA DE COMPRAS ===\n\n");
            sb.append("ID | Cliente | Película | Sala | Boletos | Total | Canal | Fecha\n");
            sb.append("-----------------------------------------------------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%d | %s | %s | %s | %d | $%.2f | %s | %s%n",
                        rs.getLong("id_compra"),
                        rs.getString("cliente"),
                        rs.getString("pelicula"),
                        rs.getString("sala"),
                        rs.getInt("cantidad"),
                        rs.getDouble("total"),
                        rs.getString("canal"),
                        rs.getTimestamp("fecha_compra")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void buscarCompraPorIdInterfaz(JTextArea resultArea) {
        String id = JOptionPane.showInputDialog("ID de compra:");
        if (id == null || id.trim().isEmpty()) return;
        
        try {
            buscarCompraPorId(Long.parseLong(id.trim()), resultArea);
        } catch (NumberFormatException e) {
            resultArea.setText("Error: ID debe ser un número válido.");
        }
    }

    private static void buscarCompraPorId(long idCompra, JTextArea resultArea) {
        String sql = "SELECT c.id_compra, u.nombre as cliente, u.email, p.titulo as pelicula, " +
                    "s.nombre as sala, f.fecha as funcion_fecha, c.cantidad, " +
                    "c.total, c.canal, c.fecha_compra " +
                    "FROM compras c " +
                    "JOIN usuarios u ON u.id_usuario = c.id_usuario " +
                    "JOIN funciones f ON f.id_funcion = c.id_funcion " +
                    "JOIN peliculas p ON p.id_pelicula = f.id_pelicula " +
                    "JOIN salas s ON s.id_sala = f.id_sala " +
                    "WHERE c.id_compra = ?";
        
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setLong(1, idCompra);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                StringBuilder sb = new StringBuilder();
                sb.append("=== DETALLE DE COMPRA ===\n\n");
                sb.append("ID Compra: ").append(rs.getLong("id_compra")).append("\n");
                sb.append("Cliente: ").append(rs.getString("cliente")).append("\n");
                sb.append("Email: ").append(rs.getString("email")).append("\n");
                sb.append("Película: ").append(rs.getString("pelicula")).append("\n");
                sb.append("Sala: ").append(rs.getString("sala")).append("\n");
                sb.append("Función: ").append(rs.getTimestamp("funcion_fecha")).append("\n");
                sb.append("Boletos: ").append(rs.getInt("cantidad")).append("\n");
                sb.append(String.format("Total: $%.2f%n", rs.getDouble("total")));
                sb.append("Canal: ").append(rs.getString("canal")).append("\n");
                sb.append("Fecha compra: ").append(rs.getTimestamp("fecha_compra"));
                
                resultArea.setText(sb.toString());
            } else {
                resultArea.setText("Compra no encontrada");
            }
            
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void mostrarDisponibilidad(JTextArea resultArea) {
        String sql = "SELECT f.id_funcion, p.titulo, s.nombre AS sala, f.fecha, f.precio, " +
                    "s.capacidad, (s.capacidad - COALESCE(SUM(c.cantidad), 0)) as disponibles " +
                    "FROM funciones f " +
                    "JOIN peliculas p ON p.id_pelicula = f.id_pelicula " +
                    "JOIN salas s ON s.id_sala = f.id_sala " +
                    "LEFT JOIN compras c ON c.id_funcion = f.id_funcion " +
                    "WHERE f.fecha > NOW() " +
                    "GROUP BY f.id_funcion, p.titulo, s.nombre, f.fecha, f.precio, s.capacidad " +
                    "ORDER BY f.fecha";
        
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== DISPONIBILIDAD DE FUNCIONES ===\n\n");
            sb.append("ID | Película | Sala | Fecha | Precio | Capacidad | Disponibles\n");
            sb.append("----------------------------------------------------------------\n");
            
            while (rs.next()) {
                int disponibles = rs.getInt("disponibles");
                if (rs.wasNull()) {
                    disponibles = rs.getInt("capacidad");
                }
                sb.append(String.format("%d | %s | %s | %s | $%.2f | %d | %d%n",
                        rs.getLong("id_funcion"),
                        rs.getString("titulo"),
                        rs.getString("sala"),
                        rs.getTimestamp("fecha"),
                        rs.getDouble("precio"),
                        rs.getInt("capacidad"),
                        disponibles));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    // ======================================================
    // MÉTODOS DE REPORTES
    // ======================================================

    private static void ejecutarReporte(String tipoReporte) {
        JTextArea resultArea = new JTextArea(20, 60);
        resultArea.setEditable(false);
        
        JScrollPane scrollPane = new JScrollPane(resultArea);
        
        JDialog dialog = new JDialog(mainFrame, "Reporte: " + tipoReporte, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.add(scrollPane);
        
        switch (tipoReporte) {
            case "📅 Ventas Diarias":
                String fecha = JOptionPane.showInputDialog("Fecha (YYYY-MM-DD):");
                if (fecha != null && !fecha.trim().isEmpty()) {
                    if (isValidDate(fecha.trim())) {
                        reporteVentasPorFecha(fecha.trim(), resultArea);
                    } else {
                        resultArea.setText("Error: Formato de fecha inválido. Use YYYY-MM-DD");
                    }
                }
                break;
            case "👥 Clientes Frecuentes":
                String mes = JOptionPane.showInputDialog("Mes (1-12):");
                if (mes != null && !mes.trim().isEmpty()) {
                    try {
                        reporteClientesFrecuentesMes(Integer.parseInt(mes.trim()), resultArea);
                    } catch (NumberFormatException e) {
                        resultArea.setText("Error: El mes debe ser un número entre 1 y 12");
                    }
                }
                break;
            case "📊 Clientes por Trimestre":
                String anio = JOptionPane.showInputDialog("Año (YYYY):");
                String trimestre = JOptionPane.showInputDialog("Trimestre (1-4):");
                if (anio != null && trimestre != null && !anio.trim().isEmpty() && !trimestre.trim().isEmpty()) {
                    try {
                        reporteClientesTrimestre(Integer.parseInt(anio.trim()), Integer.parseInt(trimestre.trim()), resultArea);
                    } catch (NumberFormatException e) {
                        resultArea.setText("Error: Año y trimestre deben ser números válidos");
                    }
                }
                break;
            case "🎬 Recaudación por Película":
                reporteRecaudacionPorPelicula(resultArea);
                break;
            case "💵 Ventas por Día":
                reporteVentasPorDia(resultArea);
                break;
            case "🏆 Top Películas":
                reporteTopPeliculas(resultArea);
                break;
        }
        
        dialog.setVisible(true);
    }

    private static void reporteVentasPorFecha(String fecha, JTextArea resultArea) {
        String call = "{CALL reporte_ventas_por_fecha(?)}";
        try (Connection c = getConn();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setDate(1, Date.valueOf(fecha));
            boolean has = cs.execute();
            StringBuilder sb = new StringBuilder();
            sb.append("=== VENTAS DEL DÍA ").append(fecha).append(" ===\n\n");
            
            int i = 1;
            while (has) {
                try (ResultSet rs = cs.getResultSet()) {
                    sb.append("-- Resultado ").append(i).append(" --\n");
                    ResultSetMetaData md = rs.getMetaData();
                    int cols = md.getColumnCount();
                    while (rs.next()) {
                        for (int col = 1; col <= cols; col++) {
                            if (col > 1) sb.append(" | ");
                            sb.append(md.getColumnLabel(col)).append(": ").append(rs.getString(col));
                        }
                        sb.append("\n");
                    }
                    sb.append("\n");
                }
                has = cs.getMoreResults();
                i++;
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void reporteClientesFrecuentesMes(int mes, JTextArea resultArea) {
        String call = "{CALL clientes_frecuentes_mes(?)}";
        try (Connection c = getConn();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setInt(1, mes);
            try (ResultSet rs = cs.executeQuery()) {
                StringBuilder sb = new StringBuilder();
                sb.append("=== CLIENTES FRECUENTES - MES ").append(mes).append(" ===\n\n");
                sb.append("ID | Nombre | Compras | Total Gastado\n");
                sb.append("-------------------------------------\n");
                
                boolean hay = false;
                while (rs.next()) {
                    hay = true;
                    sb.append(String.format("%d | %s | %d | $%.2f%n",
                            rs.getInt("id_usuario"),
                            rs.getString("nombre_completo"),
                            rs.getInt("compras"),
                            rs.getDouble("total_gastado")));
                }
                if (!hay) sb.append("No se encontraron clientes con >= 3 compras en ese mes.");
                resultArea.setText(sb.toString());
            }
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void reporteClientesTrimestre(int anio, int trimestre, JTextArea resultArea) {
        String call = "{CALL reporte_clientes_trimestre(?, ?)}";
        try (Connection c = getConn();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setInt(1, anio);
            cs.setInt(2, trimestre);
            try (ResultSet rs = cs.executeQuery()) {
                StringBuilder sb = new StringBuilder();
                sb.append("=== CLIENTES VIGENTES - TRIMESTRE ").append(trimestre).append(" ").append(anio).append(" ===\n\n");
                sb.append("ID | Nombre | Email | Boletos | Total Gastado | Compras\n");
                sb.append("--------------------------------------------------------\n");
                
                boolean hay = false;
                while (rs.next()) {
                    hay = true;
                    sb.append(String.format("%d | %s | %s | %d | $%.2f | %d%n",
                            rs.getInt("id_usuario"),
                            rs.getString("nombre_completo"),
                            rs.getString("email"),
                            rs.getInt("total_boletos"),
                            rs.getDouble("total_gastado"),
                            rs.getInt("total_compras")));
                }
                if (!hay) sb.append("No hay clientes en ese período.");
                resultArea.setText(sb.toString());
            }
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void reporteRecaudacionPorPelicula(JTextArea resultArea) {
        String sql = "SELECT p.titulo AS pelicula, SUM(c.total) AS recaudacion " +
                     "FROM compras c " +
                     "JOIN funciones f ON f.id_funcion = c.id_funcion " +
                     "JOIN peliculas p ON p.id_pelicula = f.id_pelicula " +
                     "GROUP BY p.titulo ORDER BY recaudacion DESC";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== RECAUDACIÓN POR PELÍCULA ===\n\n");
            sb.append("Película | Recaudación\n");
            sb.append("--------------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%s | $%.2f%n",
                        rs.getString("pelicula"),
                        rs.getDouble("recaudacion")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void reporteVentasPorDia(JTextArea resultArea) {
        String sql = "SELECT DATE(c.fecha_compra) AS dia, SUM(c.total) AS total_dia, COUNT(*) AS compras " +
                     "FROM compras c GROUP BY DATE(c.fecha_compra) ORDER BY dia DESC";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== VENTAS POR DÍA ===\n\n");
            sb.append("Día | Total | #Compras\n");
            sb.append("----------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%s | $%.2f | %d%n",
                        rs.getDate("dia"),
                        rs.getDouble("total_dia"),
                        rs.getInt("compras")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }

    private static void reporteTopPeliculas(JTextArea resultArea) {
        String sql = "SELECT p.titulo, COUNT(c.id_compra) as ventas, SUM(c.cantidad) as boletos, SUM(c.total) as recaudacion " +
                     "FROM compras c " +
                     "JOIN funciones f ON f.id_funcion = c.id_funcion " +
                     "JOIN peliculas p ON p.id_pelicula = f.id_pelicula " +
                     "GROUP BY p.titulo ORDER BY recaudacion DESC LIMIT 10";
        try (Connection c = getConn();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== TOP 10 PELÍCULAS MÁS VENDIDAS ===\n\n");
            sb.append("Película | Ventas | Boletos | Recaudación\n");
            sb.append("-----------------------------------------\n");
            
            while (rs.next()) {
                sb.append(String.format("%s | %d | %d | $%.2f%n",
                        rs.getString("titulo"),
                        rs.getInt("ventas"),
                        rs.getInt("boletos"),
                        rs.getDouble("recaudacion")));
            }
            resultArea.setText(sb.toString());
        } catch (SQLException e) {
            resultArea.setText("Error: " + e.getMessage());
        }
    }
}