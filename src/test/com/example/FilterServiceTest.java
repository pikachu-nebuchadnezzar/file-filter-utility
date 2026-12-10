package com.example;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class FilterServiceTest {

    public static void main(String[] args) throws IOException {
        FilterService filterService =
                new FilterService("output-", Paths.get("src/test/resources/output"), false);
        filterService.processFile(Paths.get("src/test/resources/input1.txt"));
        filterService.processFile(Paths.get("src/test/resources/input2.txt"));
        filterService.close();
    }
}