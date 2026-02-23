package com.web_service.pedidos;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

public class PedidoSpecifications {

    public static Specification<Pedido> conUsuario(Long usuarioId) {
        return (root, query, cb) -> usuarioId == null ? null : cb.equal(root.get("usuario").get("id"), usuarioId);
    }

    public static Specification<Pedido> conParada(Long paradaId) {
        return (root, query, cb) -> paradaId == null ? null : cb.equal(root.get("parada").get("id"), paradaId);
    }

    public static Specification<Pedido> conLinea(Long lineaId) {
        return (root, query, cb) -> lineaId == null ? null : cb.equal(root.get("lineaProduccion").get("id"), lineaId);
    }

    public static Specification<Pedido> entreFechas(LocalDateTime desde, LocalDateTime hasta) {
        return (root, query, cb) -> {
            if (desde != null && hasta != null) {
                return cb.between(root.get("fecha"), desde, hasta);
            } else if (desde != null) {
                return cb.greaterThanOrEqualTo(root.get("fecha"), desde);
            } else if (hasta != null) {
                return cb.lessThanOrEqualTo(root.get("fecha"), hasta);
            }
            return null;
        };
    }

    public static Specification<Pedido> noRecibidos() {
        return (root, query, cb) -> cb.notEqual(root.get("estado"), EstadoPedido.RECIBIDO);
    }
}
