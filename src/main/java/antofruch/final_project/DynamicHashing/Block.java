package antofruch.final_project.DynamicHashing;

import java.io.*;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Block<T extends IData> implements IRecord {

    private final int blockFactor;
    private final ArrayList<T> records;
    private final Class<T> classType;

    private int validCount;

    public Block(int paBlockFactor, Class paClassType) {
        this.blockFactor = paBlockFactor;
        this.classType = paClassType;

        this.records = new ArrayList<>(paBlockFactor);
        for (int i =0; i<blockFactor; ++i){
            try {
                this.records.add((T) classType.newInstance().createClass());
            } catch (InstantiationException | IllegalAccessException e){
                Logger.getLogger(Block.class.getName()).log(Level.SEVERE, null, e);
            }
        }
        validCount = 0;
    }

    public boolean insertRecord(T record){
        if(validCount >= blockFactor){
            return false;
        }

        records.set(validCount, record);
        validCount++;
        return true;
    }

    public ArrayList<T> getRecords(){
        return records;
    }

    @Override
    public byte[] ToByteArray() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(validCount);
            for (T r : records)
                for (byte b: r.ToByteArray())
                    dataStream.writeByte(b);
        } catch (IOException e){
            Logger.getLogger(Block.class.getName()).log(Level.SEVERE, null, e);
        }

        return byteStream.toByteArray();
    }

    @Override
    public void FromByteArray(byte[] paArray) {
        ByteArrayInputStream byteStream = new ByteArrayInputStream(paArray);
        DataInputStream dataStream = new DataInputStream(byteStream);
        try {
            validCount = dataStream.readInt();
            for (int i = 0; i < blockFactor; i++) {
                byte[] recordBytes = new byte[records.get(i).getSize()];
                dataStream.readFully(recordBytes);
                records.get(i).FromByteArray(recordBytes);
            }
        } catch (IOException e){
            Logger.getLogger(Block.class.getName()).log(Level.SEVERE, null, e);
        }
    }

    @Override
    public int getSize() {
        try {
            return classType.newInstance().getSize() * blockFactor + Integer.BYTES;
        } catch (InstantiationException | IllegalAccessException e){
            Logger.getLogger(Block.class.getName()).log(Level.SEVERE, null, e);
        }
        return 0;
    }

    public int getValidCount(){
        return validCount;
    }

    public boolean isFull(){
        return validCount == blockFactor;
    }

    @Override
    public String toString() {
        StringBuilder str = new StringBuilder("\nBlock {");
        for (int i=0;i<validCount;i++){
            str.append("\n   ").append(records.get(i));
        }
        str.append("\n}");

        return str.toString();

    }
}
