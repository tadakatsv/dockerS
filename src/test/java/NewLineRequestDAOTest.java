import org.example.DAO.ClientDAO;
import org.example.DAO.ConnectedAreaDAO;
import org.example.DAO.NewLineRequestDAO;
import org.example.DatabaseConnection;
import org.example.model.NewLineRequest;
import org.example.model.Client;
import org.example.model.ConnectedArea;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NewLineRequestDAOTest {

    private static final NewLineRequestDAO dao = new NewLineRequestDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final ConnectedAreaDAO areaDAO = new ConnectedAreaDAO();

    private static int clientId;
    private static int areaId;
    private static int requestId;

    @BeforeAll
    public static void setup() {
        clientDAO.addClient(new Client("Нова Лінія Тест", "вул. Кабельна", "newline@example.com"));
        clientId = clientDAO.getAllClients().stream()
                .filter(c -> c.getContactInfo().equals("newline@example.com"))
                .findFirst().get().getId();

        areaDAO.addArea(new ConnectedArea("Зона Лінії", false));
        areaId = areaDAO.getAllAreas().stream()
                .filter(a -> a.getName().equals("Зона Лінії"))
                .findFirst().get().getId();
    }

    @AfterAll
    public static void cleanup() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM new_line_requests WHERE client_id = " + clientId);
            stmt.executeUpdate("DELETE FROM connected_areas WHERE id = " + areaId);
            stmt.executeUpdate("DELETE FROM clients WHERE id = " + clientId);
        } catch (Exception e) {
            fail("Помилка очищення: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddNewLineRequest() {
        NewLineRequest r = new NewLineRequest(clientId, areaId, LocalDate.now(), "Кабель, роутер", "Для тесту", "Очікує");
        dao.addRequest(r);

        List<NewLineRequest> all = dao.getAllRequests();
        NewLineRequest found = all.stream()
                .filter(req -> req.getClientId() == clientId)
                .findFirst().orElse(null);

        assertNotNull(found);
        requestId = found.getId();
    }

    @Test
    @Order(2)
    public void testUpdateNewLineRequest() {
        NewLineRequest r = dao.getById(requestId);
        assertNotNull(r);

        System.out.println("ID заявки: " + r.getId());
        System.out.println("Статус ДО оновлення: " + r.getStatus());

        r.setStatus("Опрацьовується");  // ← саме цей рядок! ❗
        dao.updateRequest(r);

        NewLineRequest updated = dao.getById(requestId);

        System.out.println("Статус ПІСЛЯ оновлення: " + updated.getStatus());
        assertEquals("Опрацьовується", updated.getStatus());
    }



    @Test
    @Order(3)
    public void testDeleteNewLineRequest() {
        dao.deleteRequest(requestId);
        NewLineRequest deleted = dao.getById(requestId);
        assertNull(deleted);
    }
}
