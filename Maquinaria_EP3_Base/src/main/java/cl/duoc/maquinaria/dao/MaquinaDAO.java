package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.model.Maquina;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface MaquinaDAO {

    /**
     * @return todas las máquinas almacenadas, cada uno como objeto de su tipo
     *         (Excavadora o CargadorFrontal), con todos sus datos y su identificador.
     */
    List<Maquina> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un registro nuevo con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Maquina maquina) throws PersistenciaException;

    /**
     * Modifica todos los datos del registro que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Maquina maquina) throws PersistenciaException;

    /**
     * Elimina el registro con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
