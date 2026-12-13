package pl.wszib.streamapi;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Order {
    private String orderId;
    private String status;
    private List<OrderItem> items;
}
