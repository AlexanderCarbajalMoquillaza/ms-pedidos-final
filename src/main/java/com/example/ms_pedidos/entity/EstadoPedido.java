package com.example.ms_pedidos.entity;

/**
 * Estados del pedido en un restaurante.
 * PENDIENTE y COMPLETADO se mantienen por compatibilidad con registros antiguos.
 */
public enum EstadoPedido {
    PENDIENTE,
    RECIBIDO,
    EN_PREPARACION,
    LISTO,
    COMPLETADO,
    ENTREGADO,
    CANCELADO;

    public boolean reservaStock() {
        return this != CANCELADO;
    }
}
