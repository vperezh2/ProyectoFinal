package posretail;
import java.sql.*;

public class DB {
    public static String DB_NAME = "pos_retail";
    public static String BASE_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static String URL = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static String USER = "root";
    public static String PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            initDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("No se encontró MySQL Connector/J. Copie mysql-connector-j.jar en la carpeta lib del proyecto.");
        } catch (SQLException e) {
            System.err.println("No se pudo crear/verificar la base de datos: " + e.getMessage());
        }
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static void initDatabase() throws SQLException {
        try (Connection c = DriverManager.getConnection(BASE_URL, USER, PASS);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            st.executeUpdate("USE " + DB_NAME);
            st.executeUpdate("CREATE TABLE IF NOT EXISTS usuarios (id INT AUTO_INCREMENT PRIMARY KEY, usuario VARCHAR(50) NOT NULL UNIQUE, nombre VARCHAR(100) NOT NULL, correo VARCHAR(120) NOT NULL, password_hash VARCHAR(64) NOT NULL, salt VARCHAR(64) NOT NULL, intentos_fallidos INT NOT NULL DEFAULT 0, bloqueado TINYINT(1) NOT NULL DEFAULT 0, activo TINYINT(1) NOT NULL DEFAULT 1, creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS proveedores (id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(120) NOT NULL, telefono VARCHAR(30), correo VARCHAR(120), direccion VARCHAR(255))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS productos (id INT AUTO_INCREMENT PRIMARY KEY, codigo VARCHAR(50) NOT NULL UNIQUE, nombre VARCHAR(150) NOT NULL, precio_compra DECIMAL(10,2) NOT NULL DEFAULT 0, precio_venta DECIMAL(10,2) NOT NULL DEFAULT 0, existencia INT NOT NULL DEFAULT 0, activo TINYINT(1) NOT NULL DEFAULT 1)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS compras (id INT AUTO_INCREMENT PRIMARY KEY, proveedor_id INT NOT NULL, fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP, total DECIMAL(10,2) NOT NULL DEFAULT 0, tipo ENUM('COMPRA','DEVOLUCION') NOT NULL DEFAULT 'COMPRA', observacion VARCHAR(255), FOREIGN KEY (proveedor_id) REFERENCES proveedores(id))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS compra_detalle (id INT AUTO_INCREMENT PRIMARY KEY, compra_id INT NOT NULL, producto_id INT NOT NULL, cantidad INT NOT NULL, costo DECIMAL(10,2) NOT NULL, subtotal DECIMAL(10,2) NOT NULL, FOREIGN KEY (compra_id) REFERENCES compras(id), FOREIGN KEY (producto_id) REFERENCES productos(id))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS ventas (id INT AUTO_INCREMENT PRIMARY KEY, fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP, cliente VARCHAR(120) DEFAULT 'Consumidor Final', tipo_pago ENUM('EFECTIVO','TARJETA','TRANSFERENCIA','CREDITO') NOT NULL DEFAULT 'EFECTIVO', total DECIMAL(10,2) NOT NULL DEFAULT 0, pagado DECIMAL(10,2) NOT NULL DEFAULT 0, cambio DECIMAL(10,2) NOT NULL DEFAULT 0, comprobante_venta VARCHAR(30) NOT NULL UNIQUE, comprobante_pago VARCHAR(30) NOT NULL UNIQUE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS venta_detalle (id INT AUTO_INCREMENT PRIMARY KEY, venta_id INT NOT NULL, producto_id INT NOT NULL, cantidad INT NOT NULL, precio DECIMAL(10,2) NOT NULL, subtotal DECIMAL(10,2) NOT NULL, FOREIGN KEY (venta_id) REFERENCES ventas(id), FOREIGN KEY (producto_id) REFERENCES productos(id))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS kardex (id INT AUTO_INCREMENT PRIMARY KEY, producto_id INT NOT NULL, fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP, tipo VARCHAR(25) NOT NULL, referencia VARCHAR(50) NOT NULL, entrada INT NOT NULL DEFAULT 0, salida INT NOT NULL DEFAULT 0, saldo INT NOT NULL DEFAULT 0, costo DECIMAL(10,2) NOT NULL DEFAULT 0, FOREIGN KEY (producto_id) REFERENCES productos(id))");
            st.executeUpdate("INSERT INTO usuarios(usuario,nombre,correo,password_hash,salt,intentos_fallidos,bloqueado,activo) VALUES ('admin','Administrador','admin@pos.local','bd02c2228eb92881f2d139875b3944b3945b0f0e18e73aca8eff74d83f341ce2','POSRetailSalt',0,0,1) ON DUPLICATE KEY UPDATE password_hash=VALUES(password_hash), salt=VALUES(salt), intentos_fallidos=0, bloqueado=0, activo=1");
            st.executeUpdate("INSERT INTO proveedores(nombre,telefono,correo,direccion) VALUES ('Proveedor General','0000-0000','proveedor@demo.com','Ciudad') ON DUPLICATE KEY UPDATE nombre=nombre");
            st.executeUpdate("INSERT INTO productos(codigo,nombre,precio_compra,precio_venta,existencia) VALUES ('P001','Producto demo',10.00,15.00,20) ON DUPLICATE KEY UPDATE codigo=codigo");
        }
    }
}
