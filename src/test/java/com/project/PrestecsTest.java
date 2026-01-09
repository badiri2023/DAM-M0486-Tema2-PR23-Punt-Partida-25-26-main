package com.project;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

import com.project.dao.Manager;
import com.project.domain.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDate;

public class PrestecsTest {

    @BeforeAll
    static void init() {
        Manager.createSessionFactory();
        System.out.println("=== INICIO TESTS FASE 4: Préstecs i Retorns ===");
    }

    @AfterAll
    static void tearDown() {
        Manager.close();
        System.out.println("=== FIN TESTS FASE 4 ===");
    }

    // TEST 1: Préstamo Exitoso (Happy Path)
    @Test
    void testCrearPrestecCorrecto() {
        System.out.println("TEST: Crear un préstamo válido");
        
        // 1. Preparar datos (Libro, Biblioteca, Ejemplar, Persona)
        Llibre l = Manager.addLlibre("ISBN-P1", "Libro Prestamo 1", "Ed P", 2020);
        Biblioteca b = Manager.addBiblioteca("Biblio P1", "Bcn", "C/ P", "9300", "p@b.cat");
        Exemplar ex = Manager.addExemplar("COD-P1", l, b);
        Persona p = Manager.addPersona("11111111A", "Ana Prestamo", "600", "ana@p.com");

        // 2. Crear Préstamo
        LocalDate hoy = LocalDate.now();
        Prestec prestec = Manager.addPrestec(ex, p, hoy, hoy.plusDays(15));

        if (prestec != null && prestec.getPrestecId() != null) {
            System.out.println("   -> PASSED: Préstamo creado con ID: " + prestec.getPrestecId());
        } else {
            System.out.println("   -> FAILED: El préstamo devolvió null");
        }
        assertNotNull(prestec);
    }

    // TEST 2: Cambio de Disponibilidad al Prestar
    @Test
    void testExemplarNoDisponibleTrasPrestamo() {
        System.out.println("TEST: El ejemplar pasa a 'No Disponible' tras prestarse");
        
        Llibre l = Manager.addLlibre("ISBN-P2", "Libro Disp", "Ed D", 2021);
        Biblioteca b = Manager.addBiblioteca("Biblio P2", "Bcn", "C/ P", "9300", "p@b.cat");
        Exemplar ex = Manager.addExemplar("COD-P2", l, b); // Nace disponible=true
        Persona p = Manager.addPersona("22222222B", "Beto Prestamo", "600", "beto@p.com");

        Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now().plusDays(15));

        // Verificamos en BD
        Exemplar exBD = helperGetExemplar(ex.getExemplarId());
        
        if (!exBD.isDisponible()) {
            System.out.println("   -> PASSED: El ejemplar ahora tiene disponible=false");
        } else {
            System.out.println("   -> FAILED: El ejemplar sigue disponible tras prestarlo");
        }
        assertFalse(exBD.isDisponible());
    }

    // TEST 3: Intentar prestar un libro ya prestado (Debe fallar)
    @Test
    void testPrestarExemplarOcupado() {
        System.out.println("TEST: Intentar prestar un ejemplar ya ocupado");
        
        Llibre l = Manager.addLlibre("ISBN-P3", "Libro Ocupado", "Ed O", 2022);
        Biblioteca b = Manager.addBiblioteca("Biblio P3", "Bcn", "C/ P", "9300", "p@b.cat");
        Exemplar ex = Manager.addExemplar("COD-P3", l, b);
        Persona p1 = Manager.addPersona("33333333C", "Carlos", "600", "c@p.com");
        Persona p2 = Manager.addPersona("44444444D", "David", "600", "d@p.com");

        // Primer préstamo (Éxito)
        Manager.addPrestec(ex, p1, LocalDate.now(), LocalDate.now().plusDays(15));

        // Segundo préstamo (Debe fallar y devolver NULL)
        Prestec prestecFallido = Manager.addPrestec(ex, p2, LocalDate.now(), LocalDate.now().plusDays(15));

        if (prestecFallido == null) {
            System.out.println("   -> PASSED: El sistema rechazó el segundo préstamo (retornó null)");
        } else {
            System.out.println("   -> FAILED: El sistema permitió prestar lo mismo dos veces");
        }
        assertNull(prestecFallido);
    }

    // TEST 4: Registrar Retorno (Happy Path)
    @Test
    void testRegistrarRetorno() {
        System.out.println("TEST: Retornar un préstamo activo");
        
        // Setup
        Llibre l = Manager.addLlibre("ISBN-R1", "Libro Retorno", "Ed R", 2020);
        Biblioteca b = Manager.addBiblioteca("Biblio R1", "Bcn", "C/ R", "9300", "r@b.cat");
        Exemplar ex = Manager.addExemplar("COD-R1", l, b);
        Persona p = Manager.addPersona("55555555E", "Elena", "600", "e@p.com");
        
        Prestec prestec = Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now().plusDays(15));
        
        // Acción: Retornar
        Manager.registrarRetornPrestec(prestec.getPrestecId(), LocalDate.now().plusDays(5));
        
        // Verificación
        Prestec prestecBD = helperGetPrestec(prestec.getPrestecId());
        
        if (!prestecBD.isActiu()) {
            System.out.println("   -> PASSED: El préstamo figura como inactivo (cerrado)");
        } else {
            System.out.println("   -> FAILED: El préstamo sigue activo");
        }
        assertFalse(prestecBD.isActiu());
        assertNotNull(prestecBD.getDataRetornReal());
    }

    // TEST 5: Disponibilidad tras Retorno
    @Test
    void testDisponibilidadTrasRetorno() {
        System.out.println("TEST: El ejemplar vuelve a estar disponible tras el retorno");
        
        Llibre l = Manager.addLlibre("ISBN-R2", "Libro Cycle", "Ed C", 2020);
        Biblioteca b = Manager.addBiblioteca("Biblio R2", "Bcn", "C/ R", "9300", "r@b.cat");
        Exemplar ex = Manager.addExemplar("COD-R2", l, b);
        Persona p = Manager.addPersona("66666666F", "Felix", "600", "f@p.com");
        
        // Prestar
        Prestec prestec = Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now().plusDays(15));
        
        // Retornar
        Manager.registrarRetornPrestec(prestec.getPrestecId(), LocalDate.now().plusDays(5));
        
        // Verificar Ejemplar
        Exemplar exBD = helperGetExemplar(ex.getExemplarId());
        
        if (exBD.isDisponible()) {
            System.out.println("   -> PASSED: El ejemplar está disponible de nuevo");
        } else {
            System.out.println("   -> FAILED: El ejemplar sigue ocupado");
        }
        assertTrue(exBD.isDisponible());
    }

    // TEST 6: Validación de Datos del Préstamo (Fechas y Persona)
    @Test
    void testDatosPrestamo() {
        System.out.println("TEST: Validar integridad de fechas y persona en el préstamo");
        
        Llibre l = Manager.addLlibre("ISBN-DATA", "L Data", "Ed D", 2020);
        Biblioteca b = Manager.addBiblioteca("B Data", "Tgn", "C/ T", "977", "t@b.cat");
        Exemplar ex = Manager.addExemplar("COD-DATA", l, b);
        Persona p = Manager.addPersona("77777777G", "Gina", "600", "g@p.com");
        
        LocalDate inicio = LocalDate.of(2025, 1, 1);
        LocalDate fin = LocalDate.of(2025, 1, 15);
        
        Prestec prestec = Manager.addPrestec(ex, p, inicio, fin);
        
        // Usamos helper para traer relaciones Lazy
        Prestec prestecBD = helperGetPrestec(prestec.getPrestecId());
        
        assertEquals(inicio, prestecBD.getDataPrestec());
        assertEquals(fin, prestecBD.getDataRetornPrevista());
        assertEquals("Gina", prestecBD.getPersona().getNom());
        
        System.out.println("   -> PASSED: Fechas y Persona correctas");
    }

    // TEST 7: Intentar retornar un préstamo inexistente
    @Test
    void testRetornarPrestamoInexistente() {
        System.out.println("TEST: Retornar ID inexistente (No debe explotar)");
        
        assertDoesNotThrow(() -> {
            Manager.registrarRetornPrestec(99999L, LocalDate.now());
        });
        System.out.println("   -> PASSED: El sistema manejó el ID inexistente sin excepción");
    }

    // TEST 8: Intentar retornar un préstamo ya cerrado
    @Test
    void testRetornarPrestamoYaCerrado() {
        System.out.println("TEST: Retornar un préstamo que ya estaba cerrado");
        
        // Crear y cerrar
        Llibre l = Manager.addLlibre("ISBN-DBL", "L Double", "Ed D", 2020);
        Biblioteca b = Manager.addBiblioteca("B DBL", "Lle", "C/ L", "973", "l@b.cat");
        Exemplar ex = Manager.addExemplar("COD-DBL", l, b);
        Persona p = Manager.addPersona("88888888H", "Hector", "600", "h@p.com");
        
        Prestec prestec = Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now().plusDays(15));
        Manager.registrarRetornPrestec(prestec.getPrestecId(), LocalDate.now()); // Primer retorno
        
        LocalDate fechaOriginal = helperGetPrestec(prestec.getPrestecId()).getDataRetornReal();

        // Intentar cerrar por segunda vez con fecha distinta
        Manager.registrarRetornPrestec(prestec.getPrestecId(), LocalDate.now().plusDays(100));
        
        LocalDate fechaFinal = helperGetPrestec(prestec.getPrestecId()).getDataRetornReal();
        
        // La fecha no debería haber cambiado
        if (fechaOriginal.equals(fechaFinal)) {
            System.out.println("   -> PASSED: El segundo retorno fue ignorado correctamente");
        } else {
            System.out.println("   -> FAILED: Se permitió sobreescribir un retorno");
        }
        assertEquals(fechaOriginal, fechaFinal);
    }

    // TEST 9: toString Préstamo
    @Test
    void testToStringPrestec() {
        System.out.println("TEST: toString del préstamo");
        Llibre l = Manager.addLlibre("ISBN-STR", "L Str", "Ed S", 2020);
        Biblioteca b = Manager.addBiblioteca("B Str", "Gir", "C/ G", "972", "g@b.cat");
        Exemplar ex = Manager.addExemplar("COD-STR", l, b);
        Persona p = Manager.addPersona("99999999I", "Ivan", "600", "i@p.com");
        
        Prestec prestec = Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now().plusDays(15));
        
        assertNotNull(prestec.toString());
        System.out.println("   -> PASSED: toString generado");
    }

    // TEST 10: Ciclo Completo (Crear, Prestar, Retornar, Volver a Prestar)
    @Test
    void testCicloCompleto() {
        System.out.println("TEST: Ciclo de vida completo del ejemplar");
        
        Llibre l = Manager.addLlibre("ISBN-CYCLE", "L Cycle", "Ed C", 2020);
        Biblioteca b = Manager.addBiblioteca("B Cycle", "Vic", "C/ V", "938", "v@b.cat");
        Exemplar ex = Manager.addExemplar("COD-CYCLE", l, b);
        Persona p = Manager.addPersona("00000000J", "Julia", "600", "j@p.com");
        
        // 1. Prestar
        Prestec p1 = Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now());
        assertNotNull(p1, "Primer préstamo OK");
        
        // 2. Retornar
        Manager.registrarRetornPrestec(p1.getPrestecId(), LocalDate.now());
        
        // 3. Volver a Prestar (Debería dejarme porque ya está disponible)
        Prestec p2 = Manager.addPrestec(ex, p, LocalDate.now(), LocalDate.now());
        
        if (p2 != null) {
            System.out.println("   -> PASSED: Se pudo volver a prestar el ejemplar");
        } else {
            System.out.println("   -> FAILED: No se pudo volver a prestar tras retorno");
        }
        assertNotNull(p2);
    }

    // ========================================================================
    // HELPERS PARA LEER DATOS COMPLETOS (EVITANDO LAZY LOADING)
    // ========================================================================
    
    private Prestec helperGetPrestec(Long id) {
        try {
            java.lang.reflect.Field field = Manager.class.getDeclaredField("factory");
            field.setAccessible(true);
            SessionFactory sf = (SessionFactory) field.get(null);
            
            try (Session session = sf.openSession()) {
                // JOIN FETCH para traer persona y ejemplar
                String hql = "SELECT p FROM Prestec p " +
                             "JOIN FETCH p.persona " +
                             "JOIN FETCH p.exemplar " +
                             "WHERE p.prestecId = :id";
                return session.createQuery(hql, Prestec.class).setParameter("id", id).uniqueResult();
            }
        } catch (Exception e) { return null; }
    }

    private Exemplar helperGetExemplar(Long id) {
        try {
            java.lang.reflect.Field field = Manager.class.getDeclaredField("factory");
            field.setAccessible(true);
            SessionFactory sf = (SessionFactory) field.get(null);
            
            try (Session session = sf.openSession()) {
                return session.find(Exemplar.class, id);
            }
        } catch (Exception e) { return null; }
    }
}
