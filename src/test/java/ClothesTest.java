import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class ClothesTest {
    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Clothes clothes = new Shirts("Футболка", Size.M, 500.0, "Чорний", "Короткий");
        assertThrows(IllegalArgumentException.class, () -> {
            clothes.setPrice(-50.0);
        });
    }
    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Shirts("", Size.L, 200.0, "Білий", "Довгий");
        });
    }
    @Test
    void shouldSortClothesUsingComparable() {
        List<Clothes> items = new ArrayList<>();
        items.add(new PoloShirt("Zara", Size.L, 900.0, "Білий", "Короткий", "На ґудзиках"));
        items.add(new Pants("Adidas", Size.M, 1500.0, "Чорний", "Regular"));
        items.add(new Jeans("Adidas", Size.M, 1200.0, "Синій", "Slim", "Dark Wash"));
        Collections.sort(items);
        assertEquals("Adidas", items.get(0).getName());
        assertEquals(1200.0, items.get(0).getPrice());
        assertEquals("Adidas", items.get(1).getName());
        assertEquals(1500.0, items.get(1).getPrice());
        assertEquals("Zara", items.get(2).getName());
    }
}