package antofruch.final_project.DynamicHashing;

import java.util.BitSet;

public interface IData<T> extends IRecord<T> {
    BitSet getHash();
    boolean myEquals(T data);
    T createClass();
}
