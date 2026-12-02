package com.eatfit.dao;

import com.eatfit.model.Comanda;
import java.util.List;
import java.util.Map;

/**
 * Contrato de acceso a datos para la entidad {@link Comanda}.
 */
public interface ComandaDAO {

    /**
     * Registra una comanda completa ejecutando una transacción JDBC atómica con verificación y
     * descuento inmediato de stock para cumplir CL-10, E-01 (CU-05) y RN-06:
     * 1. Verifica existencias reales en BD bloqueando filas (FOR UPDATE). Si falta stock, hace rollback y lanza excepción.
     * 2. Descuenta el inventario consumido en ingredientes.
     * 3. Inserta la cabecera en comandas recuperando el id_comanda generado.
     * 4. Inserta cada BolPersonalizado y sus líneas en bol_ingredientes.
     * 5. Agrupa los PlatoFijo repetidos para registrar las cantidades en comanda_platos_fijos sin violar la clave primaria.
     *
     * @param comanda Comanda a persistir
     * @return {@code true} si la comanda y todos sus ítems se registraron y descontaron satisfactoriamente
     * @throws IllegalStateException Si no hay existencias suficientes de algún ingrediente (E-01)
     */
    boolean saveConDescuentoStock(Comanda comanda);

    /**
     * Recupera el listado histórico de comandas ordenadas cronológicamente de más reciente a más antigua.
     *
     * @return Lista de comandas registradas
     */
    List<Comanda> findAll();

    /**
     * Actualiza el estado operativo de una comanda (ej. 'PENDIENTE', 'EN_PREPARACION', 'SERVIDO', 'CANCELADO').
     *
     * @param idComanda Identificador de la comanda
     * @param nuevoEstado Nuevo estado según restricción CHECK de BD
     * @return {@code true} si el estado fue actualizado, {@code false} en caso contrario
     */
    boolean updateEstado(int idComanda, String nuevoEstado);

    /**
     * Busca una comanda por su identificador único.
     *
     * @param idComanda Identificador de la comanda
     * @return Objeto Comanda o {@code null} si no existe
     */
    Comanda findById(int idComanda);

    /**
     * Realiza el borrado lógico (oculto = 1) de todas las comandas de una mesa al cerrar su sesión.
     *
     * @param numeroMesa Número de mesa cuya sesión se cierra
     * @return {@code true} si la actualización se ejecutó correctamente
     */
    boolean ocultarComandasPorMesa(int numeroMesa);

    /**
     * Obtiene las métricas agregadas de ventas del día actual (CURDATE()),
     * incluyendo comandas activas y cerradas (oculto = 0 y oculto = 1).
     *
     * @return Mapa con facturacionTotal, totalComandas, ticketMedio y productoMasVendido
     */
    Map<String, Object> obtenerResumenDiario();

    /**
     * Lista todas las comandas registradas en la fecha actual (CURDATE()),
     * incluyendo activas y cerradas, ordenadas de más reciente a más antigua.
     *
     * @return Lista de comandas de hoy
     */
    List<Comanda> listarComandasDeHoy();

    /**
     * Cancela atómicamente una comanda si y solo si sigue en estado PENDIENTE,
     * marcándola como CANCELADO y oculto = 1, y restaurando en inventario los gramos
     * de todos los ingredientes consumidos por sus boles personalizados y platos fijos.
     *
     * @param idComanda Identificador de la comanda
     * @return {@code true} si se canceló y restauró el stock; {@code false} si ya no estaba PENDIENTE
     */
    boolean cancelarComandaSiPendiente(int idComanda);
}
