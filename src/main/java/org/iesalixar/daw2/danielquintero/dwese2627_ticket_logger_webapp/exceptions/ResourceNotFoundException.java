package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions;

import lombok.Getter;

/**
 * Excepción genérica que indica que no se ha encontrado un recurso en la aplicación.
 * Se utiliza típicamente en la capa de servicios cuando, tras consultar el DAO,
 * no existe una entidad con el valor buscado (por ejemplo, un usuario con id=5).
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {

    /** Nombre del recurso/entidad que no se ha encontrado (por ejemplo: "user", "role"). */
    private final String resource;

    /** Campo utilizado en la búsqueda (por ejemplo: "id", "email"). */
    private final String field;

    /** Valor concreto con el que se intentó localizar el recurso. */
    private final Object value;

    /**
     * Construye una excepción indicando el recurso y el criterio de búsqueda que no ha devuelto resultados.
     *
     * @param resource nombre del recurso/entidad (ej. {@code "user"}).
     * @param field    nombre del campo usado como criterio de búsqueda (ej. {@code "id"}).
     * @param value    valor usado en la búsqueda (ej. {@code 5}).
     */
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(resource + " not found (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
}
