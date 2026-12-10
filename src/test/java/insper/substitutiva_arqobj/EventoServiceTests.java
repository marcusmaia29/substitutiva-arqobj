package insper.substitutiva_arqobj;

import insper.substitutiva_arqobj.evento.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoServiceTests {
    @Mock
    EventoRepository repository;
    @InjectMocks
    EventoService service;

    @Test void criarResetaIdEUsaRepository() {
        Evento evento = new Evento(); evento.setId(99L); evento.setNome("Exemplo");
        when(repository.save(evento)).thenReturn(evento);
        assertSame(evento, service.criar(evento)); assertNull(evento.getId());
        verify(repository).save(evento);
    }
    @Test void listarConsultaRepository() {
        when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.listar().isEmpty()); verify(repository).findAll();
    }
    @Test void buscarInexistenteRetorna404() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        var failure = assertThrows(ResponseStatusException.class, () -> service.buscar(1L));
        assertEquals(404, failure.getStatusCode().value());
    }
    @Test void atualizarPreservaIdEAlteraCampos() {
        Evento original = new Evento(); original.setId(1L);
        Evento dados = new Evento(); dados.setId(99L); dados.setNome("Novo"); dados.setDescricao("Descricao");
        when(repository.findById(1L)).thenReturn(Optional.of(original));
        when(repository.save(original)).thenReturn(original);
        var result = service.atualizar(1L, dados);
        assertEquals(1L, result.getId()); assertEquals("Novo", result.getNome());
        assertEquals("Descricao", result.getDescricao()); verify(repository).save(original);
    }
    @Test void excluirRemoveSomenteItemEncontrado() {
        Evento evento = new Evento(); evento.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(evento));
        service.excluir(1L); verify(repository).delete(evento);
    }
}
