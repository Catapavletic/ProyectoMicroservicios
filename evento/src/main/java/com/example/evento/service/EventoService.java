package com.example.evento.service;

import com.example.evento.model.Evento;
import com.example.evento.repository.EventoRepository;
import com.example.evento.webclient.ComunaClient;
import com.example.evento.webclient.UsuarioClient;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EventoService {

    private static final Logger logger = LoggerFactory.getLogger(EventoService.class);

    private final EventoRepository eventoRepository;
    private final ComunaClient comunaClient;
    private final UsuarioClient usuarioClient;

    public List<Evento> getAllEventos() {
        logger.info("Obteniendo listado de eventos");
        return eventoRepository.findAll();
    }

    public Optional<Evento> getEventoById(Integer id) {
        logger.info("Buscando evento {}", id);
        return eventoRepository.findById(id);
    }

    public Evento createEvento(Evento evento) {
        logger.info("Registrando evento {}", evento.getNombreEvento());

        if (evento.getNombreEvento() == null || evento.getNombreEvento().isBlank()) {
            throw new RuntimeException("El nombre del evento es obligatorio");
        }

        if (evento.getFechaEvento() == null || evento.getFechaEvento().isBlank()) {
            throw new RuntimeException("La fecha del evento es obligatoria");
        }

        Boolean existeComuna = comunaClient.existeComuna(Long.valueOf(evento.getIdComuna()));
        if (existeComuna == null || !existeComuna) {
            logger.warn("La comuna indicada no existe: {}", evento.getIdComuna());
            throw new RuntimeException("La comuna indicada no existe");
        }

        Boolean existeUsuario = usuarioClient.existeUsuario(Long.valueOf(evento.getIdUsuario()));
        if (existeUsuario == null || !existeUsuario) {
            logger.warn("El usuario indicado no existe: {}", evento.getIdUsuario());
            throw new RuntimeException("El usuario indicado no existe");
        }

        Evento nuevo = eventoRepository.save(evento);
        logger.info("Evento registrado ID {}", nuevo.getIdEvento());
        return nuevo;
    }

    public Evento updateEvento(Integer id, Evento eventoActualizado) {
        logger.info("Actualizando evento {}", id);

        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        evento.setNombreEvento(eventoActualizado.getNombreEvento());
        evento.setFechaEvento(eventoActualizado.getFechaEvento());

        return eventoRepository.save(evento);
    }

    public void deleteEvento(Integer id) {
        logger.info("Eliminando evento {}", id);

        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        eventoRepository.delete(evento);
        logger.info("Evento eliminado {}", id);
    }
}