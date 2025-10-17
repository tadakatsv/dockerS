import org.example.DAO.ClientDAO;
import org.example.DAO.ContractDAO;
import org.example.DAO.InvoiceDAO;
import org.example.DAO.TariffPlanDAO;
import org.example.DatabaseConnection;
import org.example.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class InvoiceDAOTest {

    private static final InvoiceDAO dao = new InvoiceDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final TariffPlanDAO tariffDAO = new TariffPlanDAO();
    private static final ContractDAO contractDAO = new ContractDAO();

    private static int clientId;
    private static int contractId;
    private static int invoiceId;

    @BeforeAll
    public static void setup() {
        clientDAO.addClient(new Client("Рахунок Тест", "вул. Оплати", "invoice@example.com"));
        clientId = clientDAO.getAllClients().stream()
                .filter(c -> c.getContactInfo().equals("invoice@example.com"))
                .findFirst().get().getId();

        tariffDAO.addTariffPlan(new TariffPlan("Тариф Рахунок", 250.0, "200 Мбіт/с", "Тест тариф"));
        int tariffId = tariffDAO.getAllTariffPlans().stream()
                .filter(t -> t.getName().equals("Тариф Рахунок"))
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
            stmt.executeUpdate("DELETE FROM invoices WHERE contract_id = " + contractId);
            stmt.executeUpdate("DELETE FROM contracts WHERE id = " + contractId);
            stmt.executeUpdate("DELETE FROM tariff_plans WHERE name = 'Тариф Рахунок'");
            stmt.executeUpdate("DELETE FROM clients WHERE id = " + clientId);
        } catch (Exception e) {
            fail("Помилка очищення: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddInvoice() {
        Invoice invoice = new Invoice(contractId, 123.45, LocalDate.now(), false);
        dao.addInvoice(invoice);

        List<Invoice> all = dao.getAllInvoices();
        Invoice found = all.stream()
                .filter(i -> i.getContractId() == contractId)
                .findFirst().orElse(null);

        assertNotNull(found);
        invoiceId = found.getId();
    }

    @Test
    @Order(2)
    public void testUpdateInvoice() {
        Invoice invoice = dao.getById(invoiceId);
        assertNotNull(invoice);

        invoice.setPaid(true);
        dao.updateInvoice(invoice);

        Invoice updated = dao.getById(invoiceId);
        assertTrue(updated.isPaid());
    }

    @Test
    @Order(3)
    public void testDeleteInvoice() {
        dao.deleteInvoice(invoiceId);
        Invoice deleted = dao.getById(invoiceId);
        assertNull(deleted);
    }
}
