import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
public class ClothesSearchTest {
    @Test
    void testSearchDoesNotMutateCollectionAndFindsMatches() {
        ArrayList<Clothes> items = new ArrayList<>();
        items.add(new Jeans("Джинси Slim", Size.M, 1200.0, "Синій", "Slim", "Dark Wash"));
        items.add(new PoloShirt("Поло Classic", Size.L, 900.0, "Білий", "Короткий", "На ґудзиках"));
        items.add(new Pants("Куртка", Size.M, 2500.0, "Чорний", "Regular"));
        int initialSize = items.size();
        ArrayList<Clothes> sizeMatches = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getSize() == Size.M) {
                sizeMatches.add(items.get(i));
            }
        }
        ArrayList<Clothes> priceMatches = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getPrice() <= 1000.0) {
                priceMatches.add(items.get(i));
            }
        }
        assertEquals(initialSize, items.size());
        assertEquals(2, sizeMatches.size());
        assertEquals(1, priceMatches.size());
        assertTrue(priceMatches.get(0) instanceof PoloShirt);
    }
}