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
public class RepairRequestDAOTest {

    private static final RepairRequestDAO dao = new RepairRequestDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final ConnectedAreaDAO areaDAO = new ConnectedAreaDAO();
    private static final ContractDAO contractDAO = new ContractDAO();
    private static final TariffPlanDAO tariffDAO = new TariffPlanDAO();

    private static int clientId;
    private static int areaId;
    private static int contractId;
    private static int requestId;

    @BeforeAll
    public static void setup() {
        clientDAO.addClient(new Client("Тест Ремонт", "вул. Ремонтна", "repair@example.com"));
        clientId = clientDAO.getAllClients().stream()
                .filter(c -> c.getContactInfo().equals("repair@example.com"))
                .findFirst().get().getId();

        areaDAO.addArea(new ConnectedArea("Зона Ремонту", true));
        areaId = areaDAO.getAllAreas().stream()
                .filter(a -> a.getName().equals("Зона Ремонту"))
                .findFirst().get().getId();

        tariffDAO.addTariffPlan(new TariffPlan("Тариф Ремонт", 180.0, "150 Мбіт/с", "Ремонтний тариф"));
        int tariffId = tariffDAO.getAllTariffPlans().stream()
                .filter(t -> t.getName().equals("Тариф Ремонт"))
                .findFirst().get().getId();

        contractDAO.addContract(new Contract(clientId, tariffId, LocalDate.now().plusMonths(12), true));
        contractId = contractDAO.getAllContracts().stream()
                .filter(c -> c.getClientId() == clientId)
                .findFirst().get().getId();
    }

    @AfterAll
    public static void cleanup() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM repair_requests WHERE client_id = " + clientId);
            stmt.executeUpdate("DELETE FROM contracts WHERE id = " + contractId);
            stmt.executeUpdate("DELETE FROM tariff_plans WHERE name = 'Тариф Ремонт'");
            stmt.executeUpdate("DELETE FROM connected_areas WHERE id = " + areaId);
            stmt.executeUpdate("DELETE FROM clients WHERE id = " + clientId);
        } catch (Exception e) {
            fail("Помилка при очищенні тестових даних: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddRepairRequest() {
        RepairRequest r = new RepairRequest(clientId, areaId, contractId, LocalDate.now(), "Середній", "Очікує");
        dao.addRepairRequest(r);

        List<RepairRequest> all = dao.getAllRepairRequests();
        RepairRequest found = all.stream()
                .filter(req -> req.getClientId() == clientId)
                .findFirst().orElse(null);

        assertNotNull(found);
        requestId = found.getId();
    }

    @Test
    @Order(2)
    public void testUpdateRepairRequest() {
        RepairRequest r = dao.getById(requestId);
        assertNotNull(r);

        r.setStatus("Завершено");
        dao.updateRepairRequest(r);

        RepairRequest updated = dao.getById(requestId);
        assertEquals("Завершено", updated.getStatus());
    }

    @Test
    @Order(3)
    public void testDeleteRepairRequest() {
        dao.deleteRepairRequest(requestId);
        RepairRequest deleted = dao.getById(requestId);
        assertNull(deleted);
    }
}
