package org.example.services;

import org.example.models.ClienteJson;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FicherosService {

    public List<ClienteJson> leerClientes(String archivo) {
        ObjectMapper mapper = new ObjectMapper();
        try (var reader = new FileReader(archivo)) {
            return mapper.readValue(reader, new TypeReference<ArrayList<ClienteJson>>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
