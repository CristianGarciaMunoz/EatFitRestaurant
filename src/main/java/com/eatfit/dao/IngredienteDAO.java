package com.eatfit.dao;

import com.eatfit.model.Ingrediente;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad {@link Ingrediente}.
 */
public interface IngredienteDAO {

    /**
     * Recupera todos los ingredientes del catálogo con sus alérgenos cargados.
     *
     * @return Lista completa de ingredientes
     */
    List<Ingrediente> findAll();

    /**
     * Recupera todos los ingredientes con estado activo (activo = TRUE) con sus alérgenos cargados.
     *
     * @return Lista de ingredientes activos
     */
    List<Ingrediente> findAllActivos();

    /**
     * Busca un ingrediente por su identificador único cargando sus alérgenos asociados.
     *
     * @param id Identificador único del ingrediente
     * @return Objeto Ingrediente o {@code null} si no existe
     */
    Ingrediente findById(int id);

    /**
     * Cuenta el número total de ingredientes activos con stock disponible igual a 0.
     * Permite validar la precondición de CU-02 y CL-08 (máximo 10 ingredientes agotados).
     *
     * @return Número de ingredientes sin stock
     */
    int countAgotados();

    /**
     * Inserta un nuevo ingrediente en el catálogo junto con sus relaciones en ingrediente_alergenos.
     *
     * @param ing Ingrediente a registrar
     * @return {@code true} si la inserción fue exitosa, {@code false} en caso contrario
     */
    boolean save(Ingrediente ing);

    /**
     * Actualiza los datos de un ingrediente y sincroniza sus alérgenos asociados en ingrediente_alergenos.
     *
     * @param ing Ingrediente con datos modificados
     * @return {@code true} si la actualización fue exitosa, {@code false} en caso contrario
     */
    boolean update(Ingrediente ing);

    /**
     * Actualiza directamente el volumen de existencias en almacén (en gramos) de un ingrediente.
     *
     * @param idIngrediente Identificador del ingrediente
     * @param nuevoStockG Nuevo valor de stock en gramos (debe ser >= 0)
     * @return {@code true} si se actualizó el stock, {@code false} en caso contrario
     */
    boolean updateStock(int idIngrediente, int nuevoStockG);

    /**
     * Aplica borrado inteligente: si el ingrediente tiene referencias históricas en boles o platos fijos,
     * realiza un borrado lógico (activo = FALSE, según FA-01 de CU-07); si no tiene referencias, ejecuta un DELETE físico.
     *
     * @param idIngrediente Identificador del ingrediente
     * @return {@code true} si se eliminó o desactivó correctamente, {@code false} en caso contrario
     */
    boolean deleteOrDeactivate(int idIngrediente);
}
