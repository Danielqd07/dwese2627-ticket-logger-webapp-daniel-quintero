package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions;

import lombok.Getter;

/**
 * Excepción genérica que indica que ya existe un recurso con un valor que debería ser único.
 * Se utiliza en la capa de servicios cuando, antes de insertar o actualizar, se comprueba
 * que un campo (como {@code email} o {@code name}) ya está siendo usado por otra entidad.
 */
@Getter
public class DuplicateResourceException extends RuntimeException {

    /** Nombre del recurso/entidad en el que se ha detectado el duplicado ("user", "role"). */
    private final String resource;

    /** Campo que debería ser único y ha provocado el conflicto ("email", "name"). */
    private final String field;

    /** Valor concreto que está duplicado ("admin@app.local"). */
    private final Object value;

    /**
     * Construye una excepción indicando el recurso y el campo cuyo valor ya existe.
     *
     * @param resource nombre del recurso/entidad donde se detecta el duplicado.
     * @param field    nombre del campo duplicado.
     * @param value    valor que ya existe para ese campo.
     */
    public DuplicateResourceException(String resource, String field, Object value) {
        super("Duplicate " + resource + " (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
}
