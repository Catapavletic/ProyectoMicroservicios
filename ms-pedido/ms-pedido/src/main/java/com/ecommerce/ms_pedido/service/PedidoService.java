package com.ecommerce.ms_pedido.service;

import com.ecommerce.ms_pedido.model.Pedido;
import com.ecommerce.ms_pedido.repository.PedidoRepository;
import com.ecommerce.ms_pedido.webclient.ClienteClient;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final Logger logger = LoggerFactory.getLogger(PedidoService.class);

    private final PedidoRepository pedidoRepository;
    private final ClienteClient clienteClient;
    
    public List<Pedido> obtenerTodosLosPedidos() {
        logger.info("Obteniendo listado de pedidos");
        return pedidoRepository.findAll();
    }

    public Optional<Pedido> obtenerPedidoPorId(Long id) {
        logger.info("Buscando pedido {}", id);
        return pedidoRepository.findById(id);
    }

    public Pedido registrarPedido(Pedido pedido) {
        logger.info("Registrando pedido para cliente {}", pedido.getClienteId());

        if (pedido.getCantidadEntrada() == null || pedido.getCantidadEntrada() < 1) {
            throw new RuntimeException("Debe comprar al menos una entrada");
        }

        if (pedido.getTotalCompra() == null || pedido.getTotalCompra() <= 0) {
            throw new RuntimeException("El total debe ser mayor que cero");
        }

        Boolean existeCliente = clienteClient.existeCliente(pedido.getClienteId());
        if (existeCliente == null || !existeCliente) {
            logger.warn("El cliente indicado no existe: {}", pedido.getClienteId());
            throw new RuntimeException("Cliente no encontrado");
        }

        Pedido nuevo = pedidoRepository.save(pedido);
        logger.info("Pedido registrado ID {}", nuevo.getIdCompra());
        return nuevo;
    }

    public Pedido actualizarPedido(Long id, Pedido pedidoActualizado) {
        logger.info("Actualizando pedido {}", id);

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        if (pedidoActualizado.getCantidadEntrada() == null || pedidoActualizado.getCantidadEntrada() < 1) {
            throw new RuntimeException("Debe comprar al menos una entrada");
        }

        if (pedidoActualizado.getTotalCompra() == null || pedidoActualizado.getTotalCompra() <= 0) {
            throw new RuntimeException("El total debe ser mayor que cero");
        }

        pedido.setFechaCompra(pedidoActualizado.getFechaCompra());
        pedido.setCantidadEntrada(pedidoActualizado.getCantidadEntrada());
        pedido.setTotalCompra(pedidoActualizado.getTotalCompra());
        pedido.setClienteId(pedidoActualizado.getClienteId());

        return pedidoRepository.save(pedido);
    }

    public void eliminarPedido(Long id) {
        logger.info("Eliminando pedido {}", id);

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        pedidoRepository.delete(pedido);
        logger.info("Pedido eliminado {}", id);
    }
}