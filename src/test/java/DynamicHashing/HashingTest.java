package DynamicHashing;

import antofruch.final_project.DynamicHashing.*;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class HashingTest {

    Hashing<Property> hashing;
    static List<Property> properties;
    static final int NB_ENTRIES = 1000000;

    @BeforeAll
    public static void generateProperties() {
        properties = new ArrayList<>();

        for (int i = 1; i <= NB_ENTRIES; i++) {
            String name = String.format("%-15s", String.format("Name_%03d", i));
            String description = String.format("%-20s", String.format("Description_%03d", i));

            properties.add(new Property(i, name, description));
        }
    }

    @BeforeEach
    public void setUp() {
        File file = new File("hashfile.bin");
        if (file.exists()) {
            file.delete();
        }
        hashing = new Hashing<>("hashfile.bin", 10);
    }

    @Test
    @DisplayName("insert test")
    public void insertTest(){
        for (Property p : properties){
            Assertions.assertTrue(hashing.insert(p));
        }
    }

    @Test
    @DisplayName("find test")
    public void findTest(){
        for (Property p : properties){
            hashing.insert(p);
        }

        for (Property p : properties){
            Property found = hashing.find(p);
            Assertions.assertNotNull(found);
            Assertions.assertTrue(found.myEquals(p));
        }
    }
}
