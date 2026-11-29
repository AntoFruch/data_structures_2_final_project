package antofruch.final_project.DynamicHashing;

public interface IRecord<T> {
    byte[] ToByteArray();
    void FromByteArray(byte[] paArray);
    int getSize();
}
