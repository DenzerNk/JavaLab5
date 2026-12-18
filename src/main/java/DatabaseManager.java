import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;
public class DatabaseManager {
    private final String url;
    private final String user;
    private final String password;
    public DatabaseManager(String configPath) throws IOException {
        if (configPath == null || configPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Не передано шлях до конфігураційного файлу.");
        }
        Properties props = new Properties();
        FileInputStream fis = new FileInputStream(configPath);
        try {
            props.load(fis);
        } finally {
            fis.close();
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        if (url == null || user == null || password == null) {
            throw new IllegalArgumentException("У конфіг-файлі мають бути db.url, db.user, db.password.");
        }
    }
    public void insertClothes(Clothes item) {
        if (item == null) {
            return;
        }
        String type = resolveType(item);
        String fit = null;
        String washStyle = null;
        String sleeveType = null;
        String collarStyle = null;
        if (item instanceof Jeans) {
            Jeans jeans = (Jeans) item;
            fit = jeans.getFit();
            washStyle = jeans.getWashStyle();
        } else if (item instanceof Pants) {
            Pants pants = (Pants) item;
            fit = pants.getFit();
        } else if (item instanceof PoloShirt) {
            PoloShirt polo = (PoloShirt) item;
            sleeveType = polo.getSleeveType();
            collarStyle = polo.getCollarStyle();
        } else if (item instanceof Shirts) {
            Shirts shirt = (Shirts) item;
            sleeveType = shirt.getSleeveType();
        }
        String sql = "INSERT INTO clotherjava.clothes "
                + "(type, name, size, price, color, fit, wash_style, sleeve_type, collar_style) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DriverManager.getConnection(url, user, password);
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, type);
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getSize().name());
            stmt.setDouble(4, item.getPrice());
            stmt.setString(5, item.getColor());
            setNullableString(stmt, 6, fit);
            setNullableString(stmt, 7, washStyle);
            setNullableString(stmt, 8, sleeveType);
            setNullableString(stmt, 9, collarStyle);
            stmt.executeUpdate();
            System.out.println("Запис збережено у БД (clotherjava.clothes, type=" + type + ").");
        } catch (SQLException e) {
            System.out.println("Помилка роботи з БД (SQLException): " + e.getMessage());
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException ignored) {
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
    private String resolveType(Clothes item) {
        if (item instanceof Jeans) {
            return "JEANS";
        }
        if (item instanceof Pants) {
            return "PANTS";
        }
        if (item instanceof PoloShirt) {
            return "POLOSHIRT";
        }
        if (item instanceof Shirts) {
            return "SHIRTS";
        }
        return "CLOTHES";
    }
    private void setNullableString(PreparedStatement stmt, int index, String value) throws SQLException {
        if (value == null) {
            stmt.setNull(index, Types.VARCHAR);
        } else {
            stmt.setString(index, value);
        }
    }
}