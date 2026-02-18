package com.abiodun.library;

import com.abiodun.library.srvices.abstracts.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class LibraryServiceTest {
    @Autowired
    private LibraryService libraryService;
    @Test
    void test_authorCanCreateNewBook(){

    }
}
