import org.example.DAO.*;
import org.example.DatabaseConnection;
import org.example.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ConnectionRequestDAOTest {

    private static final ConnectionRequestDAO dao = new ConnectionRequestDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final ContractDAO contractDAO = new ContractDAO();
    private static final TariffPlanDAO tariffDAO = new TariffPlanDAO();
    private static final ConnectedAreaDAO areaDAO = new ConnectedAreaDAO();

    private static int clientId;
    private static int areaId;
    private static int contractId;
    private static int requestId;

    @BeforeAll
    public static void setup() {
        clientDAO.addClient(new Client("Заявка Тест", "вул. Підключення", "request@example.com"));
        clientId = clientDAO.getAllClients().stream()
                .filter(c -> c.getContactInfo().equals("request@example.com"))
                .findFirst().get().getId();

        tariffDAO.addTariffPlan(new TariffPlan("Підключення тариф", 120.0, "100 Мбіт/с", "test"));
        int tariffId = tariffDAO.getAllTariffPlans().stream()
                .filter(t -> t.getName().equals("Підключення тариф"))
                .findFirst().get().getId();

        contractDAO.addContract(new Contract(clientId, tariffId, LocalDate.now().plusYears(1), true));
        contractId = contractDAO.getAllContracts().stream()
                .filter(c -> c.getClientId() == clientId)
                .findFirst().get().getId();

        areaDAO.addArea(new ConnectedArea("Тестова зона", true));
        areaId = areaDAO.getAllAreas().stream()
                .filter(a -> a.getName().equals("Тестова зона"))
                .findFirst().get().getId();
    }

    @AfterAll
    public static void cleanup() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM connection_requests WHERE client_id = " + clientId);
            stmt.executeUpdate("DELETE FROM contracts WHERE id = " + contractId);
            stmt.executeUpdate("DELETE FROM tariff_plans WHERE name = 'Підключення тариф'");
            stmt.executeUpdate("DELETE FROM connected_areas WHERE id = " + areaId);
            stmt.executeUpdate("DELETE FROM clients WHERE id = " + clientId);
        } catch (Exception e) {
            fail("Помилка при очищенні тестових даних: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddConnectionRequest() {
        ConnectionRequest r = new ConnectionRequest(clientId, areaId, contractId, LocalDate.now(), "Очікує");
        dao.addConnectionRequest(r);

        List<ConnectionRequest> all = dao.getAllConnectionRequests();
        ConnectionRequest found = all.stream()
                .filter(req -> req.getClientId() == clientId)
                .findFirst().orElse(null);

        assertNotNull(found);
        requestId = found.getId();
    }

    @Test
    @Order(2)
    public void testUpdateConnectionRequest() {
        ConnectionRequest r = dao.getById(requestId);
        assertNotNull(r);

        r.setStatus("Завершено");
        dao.updateConnectionRequest(r);

        ConnectionRequest updated = dao.getById(requestId);
        assertEquals("Завершено", updated.getStatus());
    }

    @Test
    @Order(3)
    public void testDeleteConnectionRequest() {
        dao.deleteConnectionRequest(requestId);
        ConnectionRequest deleted = dao.getById(requestId);
        assertNull(deleted);
    }
}
