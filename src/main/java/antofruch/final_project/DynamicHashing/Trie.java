package antofruch.final_project.DynamicHashing;

import java.util.BitSet;

public class Trie {
    static private class Node {
        private Node left;
        private Node right;

        private boolean isLeaf = true;
        private long blockAddress = -1;

        public String toString(String prefix) {
            StringBuilder str = new StringBuilder("[Node]");
            if (isLeaf){
              str.append(" (LEAF) addr:").append(blockAddress).append(" {{BLOCK:").append(blockAddress).append("|").append(prefix).append("}}");
            } else {
                str.append("\n").append(prefix).append("├──(0)").append(left.toString( prefix + "|   "));
                str.append("\n").append(prefix).append("└──(1)").append(right.toString( prefix + "    "));
            }
            return str.toString();
        }
    }

    private final Node root;

    public Trie(){
        root = new Node();
        root.blockAddress = 0;
    }

    public long findBlockAddress(BitSet hash) {
        Node current = root;
        int depth = 0;

        while (!current.isLeaf) {
            if (!hash.get(depth)) {
                current = current.left;
            } else {
                current = current.right;
            }
            depth++;
        }

        return current.blockAddress;
    }

    public int splitLeaf(BitSet hash, long newBlockAddress){
        Node current = root;
        int depth = 0;

        while (!current.isLeaf) {
            if (!hash.get(depth)) {
                current = current.left;
            } else {
                current = current.right;
            }
            depth++;
        }

        current.left = new Node();
        current.left.blockAddress = current.blockAddress;
        current.right = new Node();
        current.right.blockAddress = newBlockAddress;

        current.isLeaf = false;
        current.blockAddress = -1;

        return depth;
    }

    @Override
    public String toString() {
        return root.toString("");
    }
}