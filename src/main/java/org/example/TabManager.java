package org.example;

import javax.swing.*;
import org.example.panel.*;

public class TabManager {

    public static JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Клієнти", new ClientPanel());
        tabs.add("Тарифи", new TariffPlanPanel());
        tabs.add("Контракти", new ContractPanel());
        tabs.add("Матеріали", new MaterialPanel());
        tabs.add("Рахунки", new InvoicePanel());
        tabs.add("Підключення", new ConnectionRequestPanel());
        tabs.add("Ремонти", new RepairRequestPanel());
        tabs.add("Нова лінія", new NewLineRequestPanel());
        tabs.add("Аналітика", new AnalyticsPanel());

        return tabs;
    }
}
