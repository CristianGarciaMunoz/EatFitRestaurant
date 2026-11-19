package com.eatfit.dao;

import com.eatfit.model.Alergeno;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad {@link Alergeno}.
 */
public interface AlergenoDAO {

    /**
     * Recupera todos los alérgenos catalogados en la base de datos.
     *
     * @return Lista de alérgenos
     */
    List<Alergeno> findAll();

    /**
     * Recupera los alérgenos asociados a un ingrediente específico.
     *
     * @param idIngrediente Identificador del ingrediente
     * @return Lista de alérgenos asociados al ingrediente
     */
    List<Alergeno> findByIngredienteId(int idIngrediente);

    /**
     * Recupera un alérgeno por su ID.
     *
     * @param id Identificador único del alérgeno
     * @return Alergeno encontrado o {@code null} si no existe
     */
    Alergeno findById(int id);
}
