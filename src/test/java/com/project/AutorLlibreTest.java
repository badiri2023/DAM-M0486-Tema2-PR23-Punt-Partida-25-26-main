package com.project;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

import com.project.dao.Manager;
import com.project.domain.Autor;
import com.project.domain.Llibre;

public class AutorLlibreTest {

    @BeforeAll
    static void init() {
        Manager.createSessionFactory();
        System.out.println("\n=== INICIO TESTS FASE 1: Autor y Llibre ===");
    }

    @AfterAll
    static void tearDown() {
        Manager.close();
        System.out.println("=== FIN TESTS FASE 1 ===\n");
    }

    @Test
    void testCrearAutor() {
        System.out.println("TEST: Creación de un autor en la base de datos");
        Autor a = Manager.addAutor("George Orwell");
        if (a != null) {
            System.out.println("   -> PASSED: Autor creado correctamente");
        } else {
            System.out.println("   -> FAILED: Autor no creado");
        }
        assertNotNull(a);
    }

    @Test
    void testCrearLlibre() {
        System.out.println("TEST: Creación de un libro en la base de datos");
        Llibre l = Manager.addLlibre("ISBN-111", "1984", "Editorial A", 1949);
        if (l != null) {
            System.out.println("   -> PASSED: Libro creado correctamente");
        } else {
            System.out.println("   -> FAILED: Libro no creado");
        }
        assertNotNull(l);
    }

    @Test
    void testAutorIdGenerat() {
        System.out.println("TEST: Comprobación de que el autor tiene ID generado");
        Autor a = Manager.addAutor("J.K. Rowling");
        if (a.getAutorId() != null) {
            System.out.println("   -> PASSED: ID de autor generado");
        } else {
            System.out.println("   -> FAILED: ID de autor no generado");
        }
        assertNotNull(a.getAutorId());
    }

    @Test
    void testLlibreIdGenerat() {
        System.out.println("TEST: Comprobación de que el libro tiene ID generado");
        Llibre l = Manager.addLlibre("ISBN-222", "Harry Potter 1", "Editorial B", 1997);
        if (l.getLlibreId() != null) {
            System.out.println("   -> PASSED: ID de libro generado");
        } else {
            System.out.println("   -> FAILED: ID de libro no generado");
        }
        assertNotNull(l.getLlibreId());
    }

    @Test
    void testNomAutor() {
        System.out.println("TEST: Validación del nombre del autor");
        Autor a = Manager.addAutor("Test Autor");
        if ("Test Autor".equals(a.getNom())) {
            System.out.println("   -> PASSED: Nombre de autor correcto");
        } else {
            System.out.println("   -> FAILED: Nombre de autor incorrecto");
        }
        assertEquals("Test Autor", a.getNom());
    }

    @Test
    void testTitolLlibre() {
        System.out.println("TEST: Validación del título del libro");
        Llibre l = Manager.addLlibre("ISBN-333", "Test Book", "Editorial C", 2000);
        if ("Test Book".equals(l.getTitol())) {
            System.out.println("   -> PASSED: Título de libro correcto");
        } else {
            System.out.println("   -> FAILED: Título de libro incorrecto");
        }
        assertEquals("Test Book", l.getTitol());
    }

    @Test
    void testIsbnLlibre() {
        System.out.println("TEST: Validación del ISBN del libro");
        Llibre l = Manager.addLlibre("ISBN-444", "Another Book", "Editorial D", 2010);
        if ("ISBN-444".equals(l.getIsbn())) {
            System.out.println("   -> PASSED: ISBN correcto");
        } else {
            System.out.println("   -> FAILED: ISBN incorrecto");
        }
        assertEquals("ISBN-444", l.getIsbn());
    }

    @Test
    void testAnyPublicacioLlibre() {
        System.out.println("TEST: Validación del año de publicación del libro");
        Llibre l = Manager.addLlibre("ISBN-555", "Year Book", "Editorial E", 2020);
        if (l.getAnyPublicacio() == 2020) {
            System.out.println("   -> PASSED: Año de publicación correcto");
        } else {
            System.out.println("   -> FAILED: Año de publicación incorrecto");
        }
        assertEquals(2020, l.getAnyPublicacio());
    }

    @Test
    void testToStringAutor() {
        System.out.println("TEST: Validación del método toString() del autor");
        Autor a = Manager.addAutor("Autor ToString");
        if (a.toString().contains("Autor ToString")) {
            System.out.println("   -> PASSED: toString contiene el nombre");
        } else {
            System.out.println("   -> FAILED: toString no contiene el nombre");
        }
        assertTrue(a.toString().contains("Autor ToString"));
    }

    @Test
    void testToStringLlibre() {
        System.out.println("TEST: Validación del método toString() del libro");
        Llibre l = Manager.addLlibre("ISBN-666", "Libro ToString", "Editorial F", 2021);
        if (l.toString().contains("Libro ToString")) {
            System.out.println("   -> PASSED: toString contiene el título");
        } else {
            System.out.println("   -> FAILED: toString no contiene el título");
        }
        assertTrue(l.toString().contains("Libro ToString"));
    }
}
