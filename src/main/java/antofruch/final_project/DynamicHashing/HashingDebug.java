package antofruch.final_project.DynamicHashing;

import java.io.File;

public class HashingDebug {
    public static void main(String[] args){
        File file = new File("hashfile.bin");
        if (file.exists()) {
            file.delete();
        }
        Hashing<Property> hashing = new Hashing<>("hashfile.bin", 2);

        Property p1 = new Property(100, "HELLO", "description");
        Property p2 = new Property(12, "HELLO", "description");
        Property p3 = new Property(8, "HELLO", "description");
        Property p4 = new Property(4, "HELLO", "description");

        hashing.insert(p1);
        System.out.println(hashing);
        hashing.insert(p2);
        System.out.println(hashing);
        hashing.insert(p3);
        System.out.println(hashing);
        hashing.insert(p4);
        System.out.println(hashing);
    }
}