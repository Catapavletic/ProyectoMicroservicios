package com.ecommerce.ms_pedido.service;

import com.ecommerce.ms_pedido.model.Pedido;
import com.ecommerce.ms_pedido.repository.PedidoRepository;
import com.ecommerce.ms_pedido.webclient.ClienteClient;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PedidoServiceTest {

    static class FakeClienteClient extends ClienteClient {
        private final boolean existe;

        FakeClienteClient(boolean existe) {
            this.existe = existe;
        }

        @Override
        public Boolean existeCliente(Long clienteId) {
            return existe;
        }
    }

    private Pedido pedidoValido() {
        Pedido p = new Pedido();
        p.setFechaCompra(LocalDate.of(2026, 7, 9));
        p.setCantidadEntrada(2);
        p.setTotalCompra(50000.0);
        p.setClienteId(1L);
        return p;
    }

    @Test
    void debeRegistrarPedidoCuandoClienteExiste() {
        PedidoRepository repository = mock(PedidoRepository.class);
        ClienteClient clienteClient = new FakeClienteClient(true);
        PedidoService service = new PedidoService(repository, clienteClient);

        Pedido pedido = pedidoValido();
        when(repository.save(any(Pedido.class))).thenReturn(pedido);

        Pedido resultado = service.registrarPedido(pedido);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getClienteId());
        verify(repository).save(pedido);
    }

    @Test
    void debeLanzarErrorCuandoClienteNoExiste() {
        PedidoRepository repository = mock(PedidoRepository.class);
        ClienteClient clienteClient = new FakeClienteClient(false);
        PedidoService service = new PedidoService(repository, clienteClient);

        Pedido pedido = pedidoValido();

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.registrarPedido(pedido));

        assertEquals("Cliente no encontrado", error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void debeListarTodosLosPedidos() {
        PedidoRepository repository = mock(PedidoRepository.class);
        ClienteClient clienteClient = new FakeClienteClient(true);
        PedidoService service = new PedidoService(repository, clienteClient);

        when(repository.findAll()).thenReturn(List.of(pedidoValido()));

        List<Pedido> resultado = service.obtenerTodosLosPedidos();

        assertEquals(1, resultado.size());
    }

    @Test
    void debeLanzarErrorSiCantidadEsCero() {
        PedidoRepository repository = mock(PedidoRepository.class);
        ClienteClient clienteClient = new FakeClienteClient(true);
        PedidoService service = new PedidoService(repository, clienteClient);

        Pedido pedido = pedidoValido();
        pedido.setCantidadEntrada(0);

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.registrarPedido(pedido));

        assertEquals("Debe comprar al menos una entrada", error.getMessage());
        verify(repository, never()).save(any());
    }
}