package storage;

import model.NetworkData;

/** Storage abstraction interface allowing XML or Database backends. */
public interface AlumniStore {
    boolean exists();
    NetworkData load() throws Exception;
    void save(NetworkData data) throws Exception;
    boolean validate();
}

