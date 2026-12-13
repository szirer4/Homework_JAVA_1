package pl.wszib.streamapi;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StreamTasks {

    public List<Integer> filterEvenNumbers(List<Integer> numbers) {
        return numbers.stream()
                .filter(number -> number % 2 == 0)
                .sorted()
                .toList();
    }

    public List<String> getExpensiveElectronics(List<Product> products) {
        return products.stream()
                .filter(product -> "Elektronika".equals(product.getCategory()))
                .filter(product -> product.getPrice() > 1000)
                .sorted(Comparator.comparingDouble(Product::getPrice).reversed())
                .map(Product::getName)
                .toList();
    }

    public Map<String, Double> getHighPayingDepartments(List<Employee> employees) {
        Map<String, Double> averages = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        LinkedHashMap::new,
                        Collectors.averagingDouble(Employee::getSalary)
                ));

        Map<String, Double> result = new LinkedHashMap<>();
        averages.entrySet().stream()
                .filter(entry -> entry.getValue() > 5000)
                .forEachOrdered(entry -> result.put(entry.getKey(),
                        Math.round(entry.getValue() * 100.0) / 100.0));
        return result;
    }

    private record ProductKey(String category, String name) {}

    public Map<String, List<ProductStats>> getTopProductsByCategory(List<Order> orders) {
        Map<String, Map<String, Long>> counts = orders.stream()
                .filter(order -> "ZREALIZOWANE".equals(order.getStatus()))
                .flatMap(order -> order.getItems().stream()
                        .map(item -> new ProductKey(item.getCategory(), item.getProductName()))
                        .distinct()) 
                .collect(Collectors.groupingBy(
                        ProductKey::category, LinkedHashMap::new,
                        Collectors.groupingBy(ProductKey::name, LinkedHashMap::new, Collectors.counting())
                ));

        Map<String, List<ProductStats>> result = new LinkedHashMap<>();
        counts.forEach((category, products) -> result.put(category, topThree(products)));
        return result;
    }

    private List<ProductStats> topThree(Map<String, Long> products) {
        Comparator<ProductStats> byCount = Comparator.comparingLong(ProductStats::getOrderCount).reversed();
        return products.entrySet().stream()
                .map(entry -> new ProductStats(entry.getKey(), entry.getValue()))
                .sorted(byCount)
                .limit(3)
                .sorted(byCount.thenComparing(ProductStats::getProductName))
                .toList();
    }
}
