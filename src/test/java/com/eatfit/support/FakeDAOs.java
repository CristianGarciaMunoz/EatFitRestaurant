package com.eatfit.support;

import com.eatfit.dao.AdministradorDAO;
import com.eatfit.dao.AlergenoDAO;
import com.eatfit.dao.ComandaDAO;
import com.eatfit.dao.IngredienteDAO;
import com.eatfit.dao.PlatoFijoDAO;
import com.eatfit.model.Administrador;
import com.eatfit.model.Alergeno;
import com.eatfit.model.Comanda;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementaciones falsas (en memoria) de los DAO.
 * <p>
 * Sustituyen a MySQL para que las pruebas unitarias se ejecuten sin base de
 * datos, de forma rápida y repetible. Se inyectan en los servicios mediante
 * los constructores que ya aceptan DAOs.
 */
public final class FakeDAOs {

    private FakeDAOs() {
    }

    /** DAO de comandas que registra lo que recibe y devuelve un resultado configurable. */
    public static class ComandaDAOFalso implements ComandaDAO {
        /** Resultado que devolverá {@link #saveConDescuentoStock(Comanda)} (simula éxito o rollback). */
        public boolean resultadoGuardar = true;
        /** Número de veces que se ha pedido guardar una comanda. */
        public int llamadasGuardar = 0;
        /** Última comanda recibida para guardar. */
        public Comanda ultimaGuardada;
        /** Número de llamadas a cualquier método que modifica datos (además de guardar). */
        public int llamadasModificacion = 0;
        /** Último estado recibido en {@link #updateEstado(int, String)}. */
        public String ultimoEstado;

        @Override
        public boolean saveConDescuentoStock(Comanda comanda) {
            llamadasGuardar++;
            ultimaGuardada = comanda;
            return resultadoGuardar;
        }

        @Override
        public List<Comanda> findAll() {
            return new ArrayList<>();
        }

        @Override
        public boolean updateEstado(int idComanda, String nuevoEstado) {
            llamadasModificacion++;
            ultimoEstado = nuevoEstado;
            return true;
        }

        @Override
        public Comanda findById(int idComanda) {
            return null;
        }

        @Override
        public boolean ocultarComandasPorMesa(int numeroMesa) {
            llamadasModificacion++;
            return true;
        }

        @Override
        public Map<String, Object> obtenerResumenDiario() {
            return new HashMap<>();
        }

        @Override
        public List<Comanda> listarComandasDeHoy() {
            return new ArrayList<>();
        }

        @Override
        public boolean cancelarComandaSiPendiente(int idComanda) {
            llamadasModificacion++;
            return true;
        }
    }

    /** DAO de ingredientes con un número de agotados configurable. */
    public static class IngredienteDAOFalso implements IngredienteDAO {
        /** Ingredientes que devolverán las consultas. */
        public List<Ingrediente> ingredientes = new ArrayList<>();
        /** Valor que devolverá {@link #countAgotados()}. */
        public int agotados = 0;

        @Override public List<Ingrediente> findAll() { return ingredientes; }
        @Override public List<Ingrediente> findAllActivos() { return ingredientes; }
        @Override public Ingrediente findById(int id) { return null; }
        @Override public int countAgotados() { return agotados; }
        @Override public boolean save(Ingrediente ing) { return true; }
        @Override public boolean update(Ingrediente ing) { return true; }
        @Override public boolean updateStock(int idIngrediente, int nuevoStockG) { return true; }
        @Override public boolean deleteOrDeactivate(int idIngrediente) { return true; }
    }

    /** DAO de platos fijos vacío (no se usa en las pruebas, pero el servicio lo exige). */
    public static class PlatoFijoDAOFalso implements PlatoFijoDAO {
        @Override public List<PlatoFijo> findAll() { return new ArrayList<>(); }
        @Override public List<PlatoFijo> findAllDisponibles() { return new ArrayList<>(); }
        @Override public PlatoFijo findById(int id) { return null; }
        @Override public boolean save(PlatoFijo plato) { return true; }
        @Override public boolean update(PlatoFijo plato) { return true; }
        @Override public boolean updateDisponibilidad(int idPlatoFijo, boolean disponible) { return true; }
        @Override public boolean deleteOrDeactivate(int idPlatoFijo) { return true; }
    }

    /** DAO de alérgenos vacío. */
    public static class AlergenoDAOFalso implements AlergenoDAO {
        @Override public List<Alergeno> findAll() { return new ArrayList<>(); }
        @Override public List<Alergeno> findByIngredienteId(int idIngrediente) { return new ArrayList<>(); }
        @Override public Alergeno findById(int id) { return null; }
    }

    /** DAO de administradores respaldado por un mapa usuario → administrador. */
    public static class AdministradorDAOFalso implements AdministradorDAO {
        /** Administradores registrados, indexados por nombre de usuario. */
        public final Map<String, Administrador> admins = new HashMap<>();
        /** Número de consultas realizadas a la "base de datos". */
        public int consultas = 0;

        @Override
        public Administrador findByUsuario(String usuario) {
            consultas++;
            return admins.get(usuario);
        }
    }
}
