package com.eatfit.service;

import com.eatfit.dao.AlergenoDAO;
import com.eatfit.dao.IngredienteDAO;
import com.eatfit.dao.PlatoFijoDAO;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;
import com.eatfit.support.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Pruebas con Mockito del servicio de catálogo (mantenimiento del administrador).
 * <p>
 * <b>Por qué se usan mocks aquí:</b> el servicio valida los datos y después
 * llama al DAO, que escribe en MySQL. Lo importante es comprobar que, si los
 * datos son inválidos, <b>nunca</b> se llega a escribir en la base de datos.
 * Eso solo se puede verificar con {@code verify(..., never())}.
 * <p>
 * Esta clase se añadió tras el análisis de JaCoCo, que mostraba que
 * CatalogoService apenas estaba cubierto.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · Servicio de catálogo con los repositorios simulados")
class CatalogoServiceMockitoTest {

    @Mock
    private IngredienteDAO ingredienteDAO;
    @Mock
    private PlatoFijoDAO platoFijoDAO;
    @Mock
    private AlergenoDAO alergenoDAO;

    private CatalogoService catalogo;

    @BeforeEach
    void preparar() {
        catalogo = new CatalogoService(ingredienteDAO, platoFijoDAO, alergenoDAO);
    }

    @Test
    @DisplayName("MK20 Ingrediente válido: se guarda exactamente el objeto recibido")
    void guardarValido() {
        Ingrediente ing = DatosPrueba.pollo();
        when(ingredienteDAO.save(any())).thenReturn(true);

        assertTrue(catalogo.guardarIngrediente(ing));

        ArgumentCaptor<Ingrediente> captor = ArgumentCaptor.forClass(Ingrediente.class);
        verify(ingredienteDAO).save(captor.capture());
        assertEquals("Pechuga de Pollo", captor.getValue().getNombre());
    }

    @Test
    @DisplayName("MK21 Ingrediente con nombre vacío o precio negativo: excepción y NO se escribe en la BD")
    void guardarInvalido() {
        Ingrediente sinNombre = DatosPrueba.pollo();
        sinNombre.setNombre("   ");
        Ingrediente precioNegativo = DatosPrueba.quinoa();
        precioNegativo.setPrecio100g(-1);

        assertThrows(IllegalArgumentException.class, () -> catalogo.guardarIngrediente(sinNombre));
        assertThrows(IllegalArgumentException.class, () -> catalogo.guardarIngrediente(precioNegativo));
        assertThrows(IllegalArgumentException.class, () -> catalogo.guardarIngrediente(null));
        verify(ingredienteDAO, never()).save(any());
    }

    @ParameterizedTest(name = "MK22 stock={0} se rechaza")
    @ValueSource(ints = {-1, -500})
    @DisplayName("MK22 Stock negativo: se rechaza sin llamar a la BD")
    void stockNegativo(int stock) {
        assertThrows(IllegalArgumentException.class, () -> catalogo.actualizarStock(5, stock));
        verify(ingredienteDAO, never()).updateStock(anyInt(), anyInt());
    }

    @Test
    @DisplayName("MK23 Límite: stock 0 (agotar a mano) es válido y se envía a la BD")
    void stockCero() {
        when(ingredienteDAO.updateStock(5, 0)).thenReturn(true);
        assertTrue(catalogo.actualizarStock(5, 0));
        verify(ingredienteDAO).updateStock(5, 0);
    }

    @Test
    @DisplayName("MK24 Plato con precio 0 o sin nombre: excepción y NO se guarda")
    void platoInvalido() {
        PlatoFijo gratis = new PlatoFijo("Gratis", "", 0.0, true);
        PlatoFijo sinNombre = new PlatoFijo("", "", 9.0, true);

        assertThrows(IllegalArgumentException.class, () -> catalogo.guardarPlatoFijo(gratis));
        assertThrows(IllegalArgumentException.class, () -> catalogo.guardarPlatoFijo(sinNombre));
        verifyNoInteractions(platoFijoDAO);
    }

    @Test
    @DisplayName("MK25 Actualizar un plato o ingrediente sin id válido: se rechaza antes de tocar la BD")
    void actualizarSinId() {
        PlatoFijo nuevo = new PlatoFijo("Nuevo", "", 9.0, true); // id 0 = aún no guardado
        Ingrediente ing = DatosPrueba.pollo();
        ing.setIdIngrediente(0);

        assertThrows(IllegalArgumentException.class, () -> catalogo.actualizarPlatoFijo(nuevo));
        assertThrows(IllegalArgumentException.class, () -> catalogo.actualizarIngrediente(ing));
        assertThrows(IllegalArgumentException.class, () -> catalogo.cambiarDisponibilidadPlato(0, true));
        assertThrows(IllegalArgumentException.class, () -> catalogo.eliminarODesactivarPlatoFijo(-3));
        assertThrows(IllegalArgumentException.class, () -> catalogo.eliminarODesactivarIngrediente(0));
        verifyNoInteractions(platoFijoDAO);
        verify(ingredienteDAO, never()).update(any());
        verify(ingredienteDAO, never()).deleteOrDeactivate(anyInt());
    }

    @Test
    @DisplayName("MK26 El repositorio devuelve una lista vacía: el servicio la devuelve vacía, no null")
    void listaVacia() {
        when(ingredienteDAO.findAllActivos()).thenReturn(List.of());
        when(platoFijoDAO.findAllDisponibles()).thenReturn(List.of());

        assertTrue(catalogo.obtenerIngredientesActivos().isEmpty());
        assertTrue(catalogo.obtenerPlatosFijosDisponibles().isEmpty());
    }

    @Test
    @DisplayName("MK27 El repositorio lanza una excepción: el servicio no la oculta (la gestiona la vista)")
    void excepcionDelRepositorio() {
        when(ingredienteDAO.countAgotados()).thenThrow(new IllegalStateException("BD no disponible"));
        assertThrows(IllegalStateException.class, () -> catalogo.isCreadorBolesOperativo());
    }

    @Test
    @DisplayName("MK28 Cambiar la disponibilidad de un plato llega al repositorio con los valores exactos")
    void cambiarDisponibilidad() {
        when(platoFijoDAO.updateDisponibilidad(10, false)).thenReturn(true);
        assertTrue(catalogo.cambiarDisponibilidadPlato(10, false));
        verify(platoFijoDAO).updateDisponibilidad(10, false);
        verifyNoMoreInteractions(platoFijoDAO);
    }
}
