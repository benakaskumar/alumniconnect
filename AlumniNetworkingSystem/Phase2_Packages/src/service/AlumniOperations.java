package service;

import java.util.List;
import model.Alumni;

public interface AlumniOperations {

    boolean validateAlumni(Alumni alumni);

    boolean register(Alumni alumni);

    boolean login(String username, String password);

    boolean canConnect(Alumni a1, Alumni a2);

    Alumni findByUsername(String username);

    List<Alumni> search(String keyword);

    List<Alumni> getAll();
}
