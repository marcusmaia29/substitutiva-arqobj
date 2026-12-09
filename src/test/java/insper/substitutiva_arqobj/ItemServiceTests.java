package insper.substitutiva_arqobj;

import insper.substitutiva_arqobj.item.*;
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
class ItemServiceTests {
    @Mock ItemRepository repository;
    @InjectMocks ItemService service;

    @Test void criarResetaIdEUsaRepository() {
        Item item = new Item(); item.setId(99L); item.setNome("Exemplo");
        when(repository.save(item)).thenReturn(item);
        assertSame(item, service.criar(item)); assertNull(item.getId());
        verify(repository).save(item);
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
        Item original = new Item(); original.setId(1L);
        Item dados = new Item(); dados.setId(99L); dados.setNome("Novo"); dados.setDescricao("Descricao");
        when(repository.findById(1L)).thenReturn(Optional.of(original));
        when(repository.save(original)).thenReturn(original);
        var result = service.atualizar(1L, dados);
        assertEquals(1L, result.getId()); assertEquals("Novo", result.getNome());
        assertEquals("Descricao", result.getDescricao()); verify(repository).save(original);
    }
    @Test void excluirRemoveSomenteItemEncontrado() {
        Item item = new Item(); item.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(item));
        service.excluir(1L); verify(repository).delete(item);
    }
}
