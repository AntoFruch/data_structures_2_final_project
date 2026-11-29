package antofruch.final_project.DynamicHashing;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Hashing<T extends IData<T>> {
    private final int blockFactor;
    private RandomAccessFile file;
    private final Trie trie;
    private Class<T> dataClass;

    public Hashing(String paFileName, int paBlockFactor){
        this.blockFactor = paBlockFactor;
        this.trie = new Trie();
        try{
            this.file = new RandomAccessFile(paFileName, "rw");
        }catch (FileNotFoundException e){
            Logger.getLogger(Hashing.class.getName()).log(Level.SEVERE, null, e);
        }
    }

    private void readBlock(long blockAddress, Block<T> b){
        byte[] blockBytes = new byte[b.getSize()];

        try {
            file.seek(blockAddress);
            file.read(blockBytes);
        } catch (IOException e) {
            Logger.getLogger(Hashing.class.getName()).log(Level.SEVERE, null, e);
        }
        b.FromByteArray(blockBytes);
    }
    private void writeBlock(long blockAddress, Block<T> b){
        byte[] blockBytes = b.ToByteArray();

        try {
            file.seek(blockAddress);
            file.write(blockBytes);
        } catch (IOException e) {
            Logger.getLogger(Hashing.class.getName()).log(Level.SEVERE, null, e);
        }
    }

    public T find(T data){
        //TODO
        BitSet hash = data.getHash();
        long blockAddress = trie.findBlockAddress(hash);
        Block<T> b = new Block<>(blockFactor, dataClass);
        readBlock(blockAddress, b);

        //+ValidCount check
        for (T record : b.getRecords()){
            if (data.myEquals(record)){
                return record;
            }
        }
        return null;
    }

    public boolean insert(T data) {
        if (dataClass == null) {
            dataClass = (Class<T>) data.getClass();
        }
        BitSet hash = data.getHash();
        long currentAddress = trie.findBlockAddress(hash);
        Block<T> currentBlock = new Block<>(blockFactor, dataClass);
        readBlock(currentAddress, currentBlock);

        if (!currentBlock.isFull()) {
            currentBlock.insertRecord(data);
            writeBlock(currentAddress, currentBlock);
            return true;
        }

        List<T> recordsToDistribute = new ArrayList<>(currentBlock.getRecords().subList(0, currentBlock.getValidCount()));
        recordsToDistribute.add(data);

        while (true) {
            long newBlockAddress = fileSize();
            int splitDepth = trie.splitLeaf(hash, newBlockAddress);

            List<T> list0 = new ArrayList<>();
            List<T> list1 = new ArrayList<>();
            for (T r : recordsToDistribute) {
                boolean bit = r.getHash().get(splitDepth);
                if (!bit) {
                    list0.add(r);
                } else {
                    list1.add(r);
                }
            }

            // Everything went well
            if (list0.size() <= blockFactor && list1.size() <= blockFactor) {
                Block<T> b0 = new Block<>(blockFactor, dataClass);
                for (T r : list0) b0.insertRecord(r);
                Block<T> b1 = new Block<>(blockFactor, dataClass);
                for (T r : list1) b1.insertRecord(r);

                writeBlock(currentAddress, b0);
                writeBlock(newBlockAddress, b1);
                return true;
            }

            // need to split again
            if (list0.size() > blockFactor) {
                Block<T> emptyB1 = new Block<>(blockFactor, dataClass);
                writeBlock(newBlockAddress, emptyB1);
            } else {
                Block<T> emptyB0 = new Block<>(blockFactor, dataClass);
                writeBlock(currentAddress, emptyB0);
                writeBlock(newBlockAddress, emptyB0); // we save an empty bloc to make file_length grow.
                currentAddress = newBlockAddress;
            }
        }
    }

    public boolean Delete(T data){
        Block<T> b;
        b = new Block<>(blockFactor, dataClass);
        //TODO
        return true;
    }

    public long fileSize(){
        try{
            return file.length();
        } catch (IOException e){
            Logger.getLogger(Hashing.class.getName()).log(Level.SEVERE, null, e);
        }
        return -1;
    }


    @Override
    public String toString() {
        Pattern pattern =
                Pattern.compile("\\{\\{BLOCK:(\\d+)\\|(.*?)}}");

        Matcher matcher = pattern.matcher(trie.toString());
        StringBuilder result = new StringBuilder("========================== HASHING ==========================\n");

        while (matcher.find()) {
            long address = Long.parseLong(matcher.group(1));
            String continuationPrefix = matcher.group(2);

            Block<T> block = new Block<>(blockFactor, dataClass);
            readBlock(address, block);

            String blockText = block.toString()
                    .replace("\n", "\n" + continuationPrefix);

            matcher.appendReplacement(
                    result,
                    Matcher.quoteReplacement(blockText)
            );
        }

        matcher.appendTail(result);
        result.append("\n=============================================================\n");
        return result.toString();
    }
}
