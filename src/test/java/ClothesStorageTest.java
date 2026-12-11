import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
public class ClothesStorageTest {
    @TempDir
    Path tempDir;
    @Test
    void testLoadSkipsInvalidLinesAndSavesValidItems() throws IOException {
        Path filePath = tempDir.resolve("test_input.txt");
        String content = String.join(System.lineSeparator(),
                "JEANS|Джинси|M|1200.0|Синій|Slim|Dark Wash",
                "BROKEN_LINE|BAD",
                "POLOSHIRT|Поло|L|900.0|Білий|Короткий|На ґудзиках"
        ) + System.lineSeparator();
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
        ClothesStorage storage = new ClothesStorage();
        ArrayList<Clothes> loaded = storage.loadFromFile(filePath.toString());
        assertEquals(2, loaded.size());
        assertTrue(loaded.get(0) instanceof Jeans);
        assertTrue(loaded.get(1) instanceof PoloShirt);
        Path outPath = tempDir.resolve("test_output.txt");
        storage.saveToFile(outPath.toString(), loaded);
        ArrayList<Clothes> reloaded = storage.loadFromFile(outPath.toString());
        assertEquals(2, reloaded.size());
    }
}