package com.eatfit.dao;

import com.eatfit.model.PlatoFijo;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad {@link PlatoFijo}.
 */
public interface PlatoFijoDAO {

    /**
     * Recupera todos los platos fijos del menú cargando sus recetas e ingredientes base con alérgenos.
     *
     * @return Lista completa de platos fijos
     */
    List<PlatoFijo> findAll();

    /**
     * Recupera únicamente los platos fijos marcados como disponibles en carta (disponible = TRUE).
     *
     * @return Lista de platos fijos disponibles
     */
    List<PlatoFijo> findAllDisponibles();

    /**
     * Busca un plato fijo por su identificador único cargando sus ingredientes base y alérgenos.
     *
     * @param id Identificador único del plato fijo
     * @return Objeto PlatoFijo o {@code null} si no existe
     */
    PlatoFijo findById(int id);

    /**
     * Inserta un nuevo plato fijo y su composición de ingredientes base en la base de datos.
     *
     * @param plato Plato fijo a registrar
     * @return {@code true} si se guardó correctamente, {@code false} en caso contrario
     */
    boolean save(PlatoFijo plato);

    /**
     * Actualiza la información de un plato fijo y sincroniza su receta base de ingredientes.
     *
     * @param plato Plato fijo con datos actualizados
     * @return {@code true} si la actualización fue exitosa, {@code false} en caso contrario
     */
    boolean update(PlatoFijo plato);

    /**
     * Modifica el estado de disponibilidad en carta de un plato fijo (RN-03).
     *
     * @param idPlatoFijo Identificador del plato fijo
     * @param disponible {@code true} para habilitarlo, {@code false} para inhabilitarlo
     * @return {@code true} si se actualizó el registro, {@code false} en caso contrario
     */
    boolean updateDisponibilidad(int idPlatoFijo, boolean disponible);

    /**
     * Elimina físicamente un plato fijo si no tiene comandas históricas asociadas;
     * en caso contrario, lo marca como no disponible ({@code disponible = FALSE}).
     *
     * @param idPlatoFijo Identificador del plato fijo
     * @return {@code true} si se eliminó o desactivó correctamente
     */
    boolean deleteOrDeactivate(int idPlatoFijo);
}
