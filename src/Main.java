interface IReport {
    String generate();
}

class SalesReport implements IReport {
    public String generate() {
        return "Отчёт по продажам: Товар A - 10000 тг, Товар B - 15000 тг";
    }
}

class UserReport implements IReport {
    public String generate() {
        return "Отчёт по пользователям: Оқила, Мара, Айдана";
    }
}

abstract class ReportDecorator implements IReport {
    protected IReport report;
    public ReportDecorator(IReport report) {
        this.report = report;
    }
}

class DateFilterDecorator extends ReportDecorator {
    private String from, to;
    public DateFilterDecorator(IReport report, String from, String to) {
        super(report);
        this.from = from;
        this.to = to;
    }
    public String generate() {
        return report.generate() + "\nФильтр по датам: c " + from + " по " + to;
    }
}

class SortingDecorator extends ReportDecorator {
    private String sortBy;
    public SortingDecorator(IReport report, String sortBy) {
        super(report);
        this.sortBy = sortBy;
    }
    public String generate() {
        return report.generate() + "\nСортировка по: " + sortBy;
    }
}

class CsvExportDecorator extends ReportDecorator {
    public CsvExportDecorator(IReport report) {
        super(report);
    }
    public String generate() {
        return report.generate() + "\nЭкспортирован в CSV файл.";
    }
}

class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) {
        super(report);
    }
    public String generate() {
        return report.generate() + "\nЭкспортирован в PDF файл.";
    }
}

interface IInternalDeliveryService {
    void deliverOrder(String orderId);
    String getStatus(String orderId);
}

class InternalDeliveryService implements IInternalDeliveryService {
    public void deliverOrder(String orderId) {
        System.out.println("Заказ " + orderId + " доставляется внутренней службой.");
    }
    public String getStatus(String orderId) {
        return "Заказ " + orderId + " в пути (внутренняя служба)";
    }
}

class ExternalLogisticsServiceA {
    public void shipItem(int itemId) {
        System.out.println("Отправлен товар ID " + itemId + " через службу A");
    }
    public String trackShipment(int shipmentId) {
        return "Статус службы A: доставляется";
    }
}

class LogisticsAdapterA implements IInternalDeliveryService {
    private ExternalLogisticsServiceA serviceA = new ExternalLogisticsServiceA();
    public void deliverOrder(String orderId) {
        int id = Integer.parseInt(orderId);
        serviceA.shipItem(id);
    }
    public String getStatus(String orderId) {
        int id = Integer.parseInt(orderId);
        return serviceA.trackShipment(id);
    }
}

class ExternalLogisticsServiceB {
    public void sendPackage(String info) {
        System.out.println("Отправлена посылка: " + info + " через службу B");
    }
    public String checkPackageStatus(String code) {
        return "Служба B: посылка в пути";
    }
}

class LogisticsAdapterB implements IInternalDeliveryService {
    private ExternalLogisticsServiceB serviceB = new ExternalLogisticsServiceB();
    public void deliverOrder(String orderId) {
        serviceB.sendPackage("Заказ " + orderId);
    }
    public String getStatus(String orderId) {
        return serviceB.checkPackageStatus(orderId);
    }
}

class DeliveryServiceFactory {
    public static IInternalDeliveryService getService(String type) {
        if (type.equalsIgnoreCase("internal")) {
            return new InternalDeliveryService();
        } else if (type.equalsIgnoreCase("A")) {
            return new LogisticsAdapterA();
        } else if (type.equalsIgnoreCase("B")) {
            return new LogisticsAdapterB();
        } else {
            System.out.println("Ошибка: неизвестный тип службы.");
            return null;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        IReport report = new SalesReport();
        report = new DateFilterDecorator(report, "01.10.2025", "31.10.2025");
        report = new SortingDecorator(report, "по сумме продаж");
        report = new CsvExportDecorator(report);
        System.out.println(report.generate());

        IInternalDeliveryService service1 = DeliveryServiceFactory.getService("internal");
        service1.deliverOrder("101");
        System.out.println(service1.getStatus("101"));

        IInternalDeliveryService service2 = DeliveryServiceFactory.getService("A");
        service2.deliverOrder("202");
        System.out.println(service2.getStatus("202"));

        IInternalDeliveryService service3 = DeliveryServiceFactory.getService("B");
        service3.deliverOrder("303");
        System.out.println(service3.getStatus("303"));
    }
}
