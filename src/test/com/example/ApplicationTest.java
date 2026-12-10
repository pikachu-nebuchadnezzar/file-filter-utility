package com.example;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {

    private static final String[] INPUT_OPTION = {"-s", "-f", "-p", "app-",
            "-o", "src/test/resources/output",
            "src/test/resources/input1.txt", "src/test/resources/input2.txt"};

    public static void main(String[] args) {
        Application app = new Application();
        app.run(INPUT_OPTION);
    }
}