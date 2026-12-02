package semester1.practice13.homework;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

class Product {
    private String sku;
    private String name;
    private double price;

    public Product(String sku, String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна має бути більше 0");
        }
        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "Product{sku='" + sku + "', name='" + name + "', price=" + price + "}";
    }
}

class Warehouse {
    private HashMap<String, Product> catalog = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0 || catalog.containsKey(p.getSku())) {
            return false;
        }
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);
        return true;
    }

    public boolean restock(String sku, int amount) {
        if (catalog.containsKey(sku) && amount > 0) {
            stock.put(sku, stock.getOrDefault(sku, 0) + amount);
            return true;
        }
        return false;
    }

    public boolean sell(String sku, int qty) {
        if (qty > 0 && stock.getOrDefault(sku, 0) >= qty) {
            stock.put(sku, stock.get(sku) - qty);
            return true;
        }
        return false;
    }

    public int removeOutOfStock() {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalInventoryValue() {
        double total = 0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            total += catalog.get(entry.getKey()).getPrice() * entry.getValue();
        }
        return total;
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse();
        HashMap<String, Product> products = new HashMap<>();

        Product[] items = {
                new Product("SKU-1", "Ноутбук Lenovo", 28000.0),
                new Product("SKU-2", "Мишка Logitech", 1200.0),
                new Product("SKU-3", "Клавіатура Keychron", 3500.0),
                new Product("SKU-4", "Кабель USB-C", 250.0)
        };
        int[] quantities = {3, 5, 2, 4};

        for (int i = 0; i < items.length; i++) {
            warehouse.addProduct(items[i], quantities[i]);
            products.put(items[i].getSku(), items[i]);
        }

        System.out.println("================ 📦 СКЛАД ТОВАРІВ (WAREHOUSE) ================");
        System.out.printf(Locale.US, "Початкова вартість складу (%d позиції): %.2f грн%n",
                warehouse.getStockCopy().size(), warehouse.getTotalInventoryValue());

        System.out.println();
        System.out.println("--- Операції руху товарів ---");

        warehouse.restock("SKU-2", 3);
        System.out.println("  ➕ Поповнення SKU-2 (+3 шт.) -> залишок: " + warehouse.getStockCopy().get("SKU-2"));

        warehouse.sell("SKU-1", 1);
        System.out.println("  ✅ Продаж SKU-1 (-1 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-1"));

        warehouse.sell("SKU-3", 2);
        System.out.println("  ✅ Продаж SKU-3 (-2 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-3"));

        if (!warehouse.sell("SKU-4", 10)) {
            System.out.println("  ⚠️ Відхилено продаж SKU-4 (10 шт.) — на складі лише "
                    + warehouse.getStockCopy().get("SKU-4") + " шт.!");
        }

        warehouse.sell("SKU-4", 4);
        System.out.println("  ✅ Продаж SKU-4 (-4 шт.)     -> залишок: " + warehouse.getStockCopy().get("SKU-4"));

        List<String> zeroSkus = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : warehouse.getStockCopy().entrySet()) {
            if (entry.getValue() == 0) {
                zeroSkus.add(entry.getKey());
            }
        }
        zeroSkus.sort(null);

        System.out.println();
        System.out.println("--- Очищення нульових залишків через Iterator ---");
        int removed = warehouse.removeOutOfStock();
        System.out.println("  🗑️ Видалено позицій із залишком 0: " + removed + " (" + String.join(", ", zeroSkus) + ")");

        HashMap<String, Integer> remaining = warehouse.getStockCopy();
        System.out.println("  • Активних позицій залишилось: " + remaining.size());

        List<String> skus = new ArrayList<>(remaining.keySet());
        skus.sort(null);
        for (String sku : skus) {
            Product p = products.get(sku);
            int qty = remaining.get(sku);
            System.out.printf(Locale.US, "  • %s (%s): %d шт. x %-8s = %.2f грн%n",
                    sku, p.getName(), qty, String.format(Locale.US, "%.2f", p.getPrice()), p.getPrice() * qty);
        }

        System.out.printf(Locale.US, "  💰 Підсумкова вартість складу: %.2f грн%n", warehouse.getTotalInventoryValue());
        System.out.println("==============================================================");
    }
}