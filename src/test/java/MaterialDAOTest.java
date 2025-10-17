import org.example.DAO.MaterialDAO;
import org.example.DatabaseConnection;
import org.example.model.Material;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MaterialDAOTest {

    private static final MaterialDAO dao = new MaterialDAO();
    private static int materialId;

    @BeforeAll
    public static void setup() {
        dao.addMaterial(new Material("Тестовий Матеріал", 50));
        Material m = dao.getAllMaterials().stream()
                .filter(mat -> mat.getName().equals("Тестовий Матеріал"))
                .findFirst().orElse(null);
        assertNotNull(m);
        materialId = m.getId();
    }

    @AfterAll
    public static void cleanup() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM materials WHERE id = " + materialId);
        } catch (Exception e) {
            fail("Помилка очищення: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddMaterial() {
        Material m = dao.getById(materialId);
        assertNotNull(m);
        assertEquals("Тестовий Матеріал", m.getName());
        assertEquals(50, m.getQuantity());
    }

    @Test
    @Order(2)
    public void testUpdateQuantity() {
        dao.updateQuantity(materialId, 100);
        Material updated = dao.getById(materialId);
        assertNotNull(updated);
        assertEquals(100, updated.getQuantity());
    }

    @Test
    @Order(3)
    public void testDeleteMaterial() {
        dao.deleteMaterial(materialId);
        Material deleted = dao.getById(materialId);
        assertNull(deleted);
    }
}
