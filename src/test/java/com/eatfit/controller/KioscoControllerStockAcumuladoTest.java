package com.eatfit.controller;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;
import com.eatfit.service.AsistenteIAService;
import com.eatfit.service.CalculadoraNutricionalService;
import com.eatfit.service.CatalogoService;
import com.eatfit.service.ComandaService;
import com.eatfit.support.DatosPrueba;
import com.eatfit.support.FakeDAOs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de regresión del defecto DEF-01: el stock se comprobaba ración a ración.
 * <p>
 * Antes de la corrección, el kiosco solo comprobaba si había stock para
 * <b>una</b> ración del plato o del bol que se estaba añadiendo, sin tener
 * en cuenta lo que ya había en la comanda. El cliente podía añadir dos
 * raciones habiendo stock para una sola, y el error no aparecía hasta enviar
 * el pedido a cocina, cuando la base de datos rechazaba la comanda entera.
 * <p>
 * Se usan componentes reales (controlador, servicio y modelo), sin mocks,
 * porque el defecto está en cómo colaboran entre sí.
 */
@DisplayName("Regresión DEF-01 · Stock acumulado de la comanda")
class KioscoControllerStockAcumuladoTest {

    private KioscoController kiosco;
    private Ingrediente pollo;
    private PlatoFijo plato;

    @BeforeEach
    void preparar() {
        ComandaService comandaService = new ComandaService(new FakeDAOs.IngredienteDAOFalso(), new FakeDAOs.ComandaDAOFalso());
        CatalogoService catalogo = new CatalogoService(new FakeDAOs.IngredienteDAOFalso(),
                new FakeDAOs.PlatoFijoDAOFalso(), new FakeDAOs.AlergenoDAOFalso());
        kiosco = new KioscoController(catalogo, comandaService,
                new AsistenteIAService(new FakeDAOs.IngredienteDAOFalso(), new FakeDAOs.PlatoFijoDAOFalso(), null),
                new CalculadoraNutricionalService());
        pollo = DatosPrueba.pollo();
        pollo.setStockDisponibleG(200);                                  // stock para UNA ración (140 g)
        plato = DatosPrueba.platoPolloQuinoa(pollo, DatosPrueba.quinoa());
    }

    @Test
    @DisplayName("CP76 Segunda ración de un plato sin stock suficiente para las dos: se rechaza al añadirla")
    void segundaRacionSinStock() {
        kiosco.agregarPlatoFijoAComanda(plato);                          // 140 g de 200 g: correcto

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> kiosco.agregarPlatoFijoAComanda(plato));           // 280 g de 200 g: debe rechazarse
        assertTrue(ex.getMessage().contains("Pechuga de Pollo"));
        assertEquals(1, kiosco.getCantidadTotalItems());
    }

    @Test
    @DisplayName("CP77 Bol + plato que comparten ingrediente: se suma lo que ya hay en la comanda")
    void bolYPlatoComparten() {
        BolPersonalizado bol = new BolPersonalizado();
        bol.agregarIngrediente(pollo, 100);                              // 100 g reservados
        kiosco.agregarBolAComanda(bol);

        assertThrows(IllegalStateException.class,
                () -> kiosco.agregarPlatoFijoAComanda(plato));           // 100 + 140 = 240 g > 200 g
        assertEquals(1, kiosco.getCantidadTotalItems());
    }

    @Test
    @DisplayName("CP78 Límite: si el stock cubre exactamente las dos raciones, se aceptan ambas")
    void stockJustoParaDos() {
        pollo.setStockDisponibleG(280);                                  // 2 × 140 g
        kiosco.agregarPlatoFijoAComanda(plato);
        assertDoesNotThrow(() -> kiosco.agregarPlatoFijoAComanda(plato));
        assertEquals(2, kiosco.getCantidadTotalItems());
    }

    @Test
    @DisplayName("CP79 Al quitar un producto de la comanda se libera su stock y se puede volver a añadir")
    void quitarLiberaStock() {
        kiosco.agregarPlatoFijoAComanda(plato);
        kiosco.eliminarPlatoFijoDeComanda(0);
        assertDoesNotThrow(() -> kiosco.agregarPlatoFijoAComanda(plato));
    }

    @Test
    @DisplayName("CP80 Dos boles con el mismo ingrediente que juntos superan el stock: el segundo se rechaza")
    void dosBoles() {
        BolPersonalizado bol1 = new BolPersonalizado();
        bol1.agregarIngrediente(pollo, 150);
        BolPersonalizado bol2 = new BolPersonalizado();
        bol2.agregarIngrediente(pollo, 100);

        kiosco.agregarBolAComanda(bol1);
        assertThrows(IllegalStateException.class, () -> kiosco.agregarBolAComanda(bol2));
        assertEquals(1, kiosco.getCantidadTotalItems());
    }
}
