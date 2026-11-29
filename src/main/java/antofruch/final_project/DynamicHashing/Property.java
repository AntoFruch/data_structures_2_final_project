package antofruch.final_project.DynamicHashing;

import java.io.*;
import java.util.BitSet;

public class Property implements IData<Property> {
    private int ID;
    private String name;
    private String description;
    private final static int NAME_LENGTH = 15;
    private final static int DESCRIPTION_LENGTH = 20;


    public Property() {
        this.ID = -1;
        this.name = String.format("%-" + NAME_LENGTH + "s", "");
        this.description = String.format("%-" + DESCRIPTION_LENGTH + "s", "");
    }

    private static String formatFixedLength(String value, int length) {
        String safe = (value == null) ? "" : value;
        if (safe.length() > length) {
            return safe.substring(0, length);
        }
        return String.format("%-" + length + "s", safe);
    }

    public Property(int id, String name, String description) {
        this.ID = id;
        this.name = formatFixedLength(name, NAME_LENGTH);
        this.description = formatFixedLength(description, DESCRIPTION_LENGTH);
    }

    @Override
    public BitSet getHash() {
        BitSet hash;
        hash = BitSet.valueOf(new long[]{this.ID});
        return hash;
    }

    @Override
    public boolean myEquals(Property data) {
        return ID == data.ID;
    }

    @Override
    public Property createClass() {
        return new Property();
    }

    @Override
    public byte[] ToByteArray() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);

        try {
            dataStream.writeInt(ID);
            dataStream.writeChars(name);
            dataStream.writeChars(description);

            return byteStream.toByteArray();
        } catch (IOException e){
            throw new IllegalStateException("Error during conversion to byte array.");
        }
    }

    @Override
    public void FromByteArray(byte[] paArray) {
        ByteArrayInputStream byteStream = new ByteArrayInputStream(paArray);
        DataInputStream dataStream = new DataInputStream(byteStream);

        try {
            ID = dataStream.readInt();
            name="";
            for (int i=0; i<NAME_LENGTH; i++){
                name+=dataStream.readChar();
            }
            description="";
            for (int i=0; i<DESCRIPTION_LENGTH; i++){
                description+=dataStream.readChar();
            }
        } catch (IOException e){
            throw new IllegalStateException("Error during conversion to byte array.");
        }

    }

    @Override
    public String toString() {
        return "Property{" +
                "ID=" + ID +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    @Override
    public int getSize() {
        return Character.BYTES * (DESCRIPTION_LENGTH + NAME_LENGTH) + Integer.BYTES;
    }
}