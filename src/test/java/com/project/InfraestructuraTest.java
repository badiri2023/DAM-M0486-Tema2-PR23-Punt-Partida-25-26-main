package com.project;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

import com.project.dao.Manager;
import com.project.domain.Biblioteca;
import com.project.domain.Exemplar;
import com.project.domain.Llibre;
import com.project.domain.Persona;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class InfraestructuraTest {

    @BeforeAll
    static void init() {
        Manager.createSessionFactory();
        System.out.println("\n=== INICIO TESTS FASE 3: Infraestructura (Biblioteca, Exemplar, Persona) ===");
    }

    @AfterAll
    static void tearDown() {
        Manager.close();
        System.out.println("=== FIN TESTS FASE 3 ===\n");
    }

    // TEST 1: Crear Biblioteca
    @Test
    void testCrearBiblioteca() {
        System.out.println("TEST: Creación de una Biblioteca");
        Biblioteca b = Manager.addBiblioteca("Biblio Central", "Barcelona", "C/ Mayor 1", "931234567", "info@bcn.cat");
        
        if (b != null && b.getBibliotecaId() != null) {
            System.out.println("   -> PASSED: Biblioteca creada con ID: " + b.getBibliotecaId());
        } else {
            System.out.println("   -> FAILED: No se creó la biblioteca");
        }
        assertNotNull(b);
        assertNotNull(b.getBibliotecaId());
    }

    // TEST 2: Crear Persona
    @Test
    void testCrearPersona() {
        System.out.println("TEST: Creación de una Persona (Usuario)");
        Persona p = Manager.addPersona("12345678Z", "Laura Test", "666777888", "laura@test.com");
        
        if (p != null && p.getPersonaId() != null) {
            System.out.println("   -> PASSED: Persona creada con ID: " + p.getPersonaId());
        } else {
            System.out.println("   -> FAILED: No se creó la persona");
        }
        assertNotNull(p);
        assertNotNull(p.getPersonaId());
    }

    // TEST 3: Crear Exemplar (Requiere Libro y Biblioteca previos)
    @Test
    void testCrearExemplar() {
        System.out.println("TEST: Creación de un Exemplar físico");
        // 1. Necesitamos un libro y una biblioteca
        Llibre l = Manager.addLlibre("ISBN-EX", "Libro Exemplar", "Ed E", 2022);
        Biblioteca b = Manager.addBiblioteca("Biblio Ex", "Girona", "C/ Norte", "972000000", "girona@bib.cat");
        
        // 2. Creamos el exemplar
        Exemplar ex = Manager.addExemplar("CODE-123", l, b);

        if (ex != null && ex.getExemplarId() != null) {
            System.out.println("   -> PASSED: Exemplar creado con ID: " + ex.getExemplarId());
        } else {
            System.out.println("   -> FAILED: No se creó el exemplar");
        }
        assertNotNull(ex);
        assertNotNull(ex.getExemplarId());
    }

    // TEST 4: Validar Relación Exemplar -> Llibre
    @Test
    void testExemplarVinculadoALibro() {
        System.out.println("TEST: Exemplar sabe de qué libro es copia");
        Llibre l = Manager.addLlibre("ISBN-REL1", "Libro Relación", "Ed R", 2021);
        Biblioteca b = Manager.addBiblioteca("Biblio Rel", "Tarragona", "C/ Sur", "977000000", "tgn@bib.cat");
        Exemplar ex = Manager.addExemplar("CODE-REL1", l, b);

        // Recuperamos con el helper para evitar LazyException
        Exemplar exBD = helperGetExemplarCompleto(ex.getExemplarId());

        if (exBD != null && exBD.getLlibre().getTitol().equals("Libro Relación")) {
            System.out.println("   -> PASSED: El exemplar apunta al libro correcto");
        } else {
            System.out.println("   -> FAILED: Relación con libro fallida");
        }
        assertEquals("Libro Relación", exBD.getLlibre().getTitol());
    }

    // TEST 5: Validar Relación Exemplar -> Biblioteca
    @Test
    void testExemplarUbicadoEnBiblioteca() {
        System.out.println("TEST: Exemplar sabe en qué biblioteca está");
        Llibre l = Manager.addLlibre("ISBN-REL2", "Libro Ubicación", "Ed U", 2021);
        Biblioteca b = Manager.addBiblioteca("Biblio Ubicación", "Lleida", "C/ Oeste", "973000000", "lleida@bib.cat");
        Exemplar ex = Manager.addExemplar("CODE-REL2", l, b);

        Exemplar exBD = helperGetExemplarCompleto(ex.getExemplarId());

        if (exBD != null && exBD.getBiblioteca().getNom().equals("Biblio Ubicación")) {
            System.out.println("   -> PASSED: El exemplar está en la biblioteca correcta");
        } else {
            System.out.println("   -> FAILED: Relación con biblioteca fallida");
        }
        assertEquals("Biblio Ubicación", exBD.getBiblioteca().getNom());
    }

    // TEST 6: Disponibilidad por defecto
    @Test
    void testExemplarDisponiblePorDefecto() {
        System.out.println("TEST: Exemplar nuevo nace disponible");
        Llibre l = Manager.addLlibre("ISBN-DISP", "Libro Disp", "Ed D", 2023);
        Biblioteca b = Manager.addBiblioteca("Biblio Disp", "Reus", "C/ Raval", "977111222", "reus@bib.cat");
        Exemplar ex = Manager.addExemplar("CODE-DISP", l, b);
        
        if (ex.isDisponible()) {
            System.out.println("   -> PASSED: isDisponible() es true");
        } else {
            System.out.println("   -> FAILED: isDisponible() es false");
        }
        assertTrue(ex.isDisponible());
    }

    // TEST 7: Multiples ejemplares del mismo libro
    @Test
    void testMultiplesExemplaresMismoLibro() {
        System.out.println("TEST: Varios exemplares del mismo libro (1:N)");
        Llibre l = Manager.addLlibre("ISBN-HP1", "Harry Potter", "Salamandra", 1997);
        Biblioteca b = Manager.addBiblioteca("Biblio HP", "London", "Baker St", "0044", "uk@bib.cat");
        
        Exemplar ex1 = Manager.addExemplar("HP-01", l, b);
        Exemplar ex2 = Manager.addExemplar("HP-02", l, b);

        assertNotNull(ex1.getExemplarId());
        assertNotNull(ex2.getExemplarId());
        assertNotEquals(ex1.getExemplarId(), ex2.getExemplarId());
        
        System.out.println("   -> PASSED: Se crearon 2 copias físicas distintas del mismo libro");
    }

    // TEST 8: Datos de Persona correctos
    @Test
    void testDatosPersona() {
        System.out.println("TEST: Verificar datos de Persona");
        Persona p = Manager.addPersona("87654321X", "Pepe Datos", "600111222", "pepe@datos.com");
        
        boolean ok = "Pepe Datos".equals(p.getNom()) && "87654321X".equals(p.getDni());
        
        if (ok) {
            System.out.println("   -> PASSED: Datos guardados correctamente");
        } else {
             System.out.println("   -> FAILED: Datos incorrectos");
        }
        assertTrue(ok);
    }

    // TEST 9: toString Exemplar (Integridad)
    @Test
    void testToStringExemplar() {
        System.out.println("TEST: Verificar toString de Exemplar");
        Llibre l = Manager.addLlibre("ISBN-STR", "L String", "Ed S", 2020);
        Biblioteca b = Manager.addBiblioteca("B String", "City", "Addr", "Tel", "Mail");
        Exemplar ex = Manager.addExemplar("CODE-STR", l, b);
        
        String s = ex.toString();
        if (s != null && !s.isEmpty()) {
             System.out.println("   -> PASSED: toString generado");
        } else {
             System.out.println("   -> FAILED: toString nulo o vacío");
        }
        assertNotNull(s);
    }

    // TEST 10: Datos de Biblioteca
    @Test
    void testDatosBiblioteca() {
        System.out.println("TEST: Verificar datos de Biblioteca");
        Biblioteca b = Manager.addBiblioteca("Biblio Datos", "Valencia", "C/ Turia", "960000000", "val@bib.cat");
        
        assertEquals("Biblio Datos", b.getNom());
        assertEquals("Valencia", b.getCiutat());
        System.out.println("   -> PASSED: Ciudad y nombre correctos");
    }

    // ========================================================================
    // HELPER PARA EVITAR LAZY INITIALIZATION EXCEPTION
    // Este método carga el Exemplar Y sus relaciones (Libro y Biblioteca)
    // ========================================================================
    private Exemplar helperGetExemplarCompleto(Long id) {
        try {
            java.lang.reflect.Field field = Manager.class.getDeclaredField("factory");
            field.setAccessible(true);
            SessionFactory sf = (SessionFactory) field.get(null);
            
            try (Session session = sf.openSession()) {
                // Hacemos JOIN FETCH para traer el libro y la biblioteca en la misma consulta
                String hql = "SELECT e FROM Exemplar e " +
                             "LEFT JOIN FETCH e.llibre " +
                             "LEFT JOIN FETCH e.biblioteca " +
                             "WHERE e.exemplarId = :id";
                
                return session.createQuery(hql, Exemplar.class)
                              .setParameter("id", id)
                              .uniqueResult();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}