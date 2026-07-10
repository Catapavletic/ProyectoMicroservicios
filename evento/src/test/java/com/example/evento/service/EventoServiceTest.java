package com.example.evento.service;

import com.example.evento.model.Evento;
import com.example.evento.repository.EventoRepository;
import com.example.evento.webclient.ComunaClient;
import com.example.evento.webclient.UsuarioClient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventoServiceTest {

    static class FakeComunaClient extends ComunaClient {
        private final boolean existe;
        FakeComunaClient(boolean existe) { this.existe = existe; }

        @Override
        public Boolean existeComuna(Long comunaId) { return existe; }
    }

    static class FakeUsuarioClient extends UsuarioClient {
        private final boolean existe;
        FakeUsuarioClient(boolean existe) { this.existe = existe; }

        @Override
        public Boolean existeUsuario(Long usuarioId) { return existe; }
    }

    private Evento eventoValido() {
        return new Evento(1, "Concierto Rock", "2026-07-15", 1, 1);
    }

    @Test
    void debeCrearEventoCuandoComunaYUsuarioExisten() {
        EventoRepository repository = mock(EventoRepository.class);
        EventoService service = new EventoService(repository,
                new FakeComunaClient(true), new FakeUsuarioClient(true));

        Evento evento = eventoValido();
        when(repository.save(any(Evento.class))).thenReturn(evento);

        Evento resultado = service.createEvento(evento);

        assertNotNull(resultado);
        assertEquals("Concierto Rock", resultado.getNombreEvento());
        verify(repository).save(evento);
    }

    @Test
    void debeLanzarErrorCuandoComunaNoExiste() {
        EventoRepository repository = mock(EventoRepository.class);
        EventoService service = new EventoService(repository,
                new FakeComunaClient(false), new FakeUsuarioClient(true));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.createEvento(eventoValido()));

        assertEquals("La comuna indicada no existe", error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void debeLanzarErrorCuandoUsuarioNoExiste() {
        EventoRepository repository = mock(EventoRepository.class);
        EventoService service = new EventoService(repository,
                new FakeComunaClient(true), new FakeUsuarioClient(false));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.createEvento(eventoValido()));

        assertEquals("El usuario indicado no existe", error.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void debeListarTodosLosEventos() {
        EventoRepository repository = mock(EventoRepository.class);
        EventoService service = new EventoService(repository,
                new FakeComunaClient(true), new FakeUsuarioClient(true));

        when(repository.findAll()).thenReturn(List.of(eventoValido()));

        List<Evento> resultado = service.getAllEventos();

        assertEquals(1, resultado.size());
    }

    @Test
    void debeLanzarErrorSiNombreEsVacio() {
        EventoRepository repository = mock(EventoRepository.class);
        EventoService service = new EventoService(repository,
                new FakeComunaClient(true), new FakeUsuarioClient(true));

        Evento evento = eventoValido();
        evento.setNombreEvento("");

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> service.createEvento(evento));

        assertEquals("El nombre del evento es obligatorio", error.getMessage());
        verify(repository, never()).save(any());
    }
}