import org.example.DAO.ConnectedAreaDAO;
import org.example.model.ConnectedArea;
import org.example.DatabaseConnection;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ConnectedAreaDAOTest {

    private static final ConnectedAreaDAO dao = new ConnectedAreaDAO();
    private static int testAreaId;

    @BeforeAll
    public static void setup() {
        dao.addArea(new ConnectedArea("Тестова Зона", false));
        ConnectedArea area = dao.getAllAreas().stream()
                .filter(a -> a.getName().equals("Тестова Зона"))
                .findFirst().orElse(null);
        assertNotNull(area);
        testAreaId = area.getId();
    }

    @AfterAll
    public static void cleanup() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM connected_areas WHERE id = " + testAreaId);
        } catch (Exception e) {
            fail("Помилка очищення: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testGetById() {
        ConnectedArea area = dao.getById(testAreaId);
        assertNotNull(area);
        assertEquals("Тестова Зона", area.getName());
        assertFalse(area.isConnected());
    }

    @Test
    @Order(2)
    public void testUpdateArea() {
        ConnectedArea area = dao.getById(testAreaId);
        area.setConnected(true);
        dao.updateArea(area);

        ConnectedArea updated = dao.getById(testAreaId);
        assertTrue(updated.isConnected());
    }

    @Test
    @Order(3)
    public void testDelete() {
        dao.deleteArea(testAreaId);
        ConnectedArea deleted = dao.getById(testAreaId);
        assertNull(deleted);
    }
}
