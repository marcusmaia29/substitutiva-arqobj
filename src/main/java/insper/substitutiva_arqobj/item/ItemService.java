package insper.substitutiva_arqobj.item;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ItemService {
    private final ItemRepository repository;

    public ItemService(ItemRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Item> listar() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Item buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item não encontrado"));
    }

    public Item criar(Item item) {
        item.setId(null);
        return repository.save(item);
    }

    public Item atualizar(Long id, Item dados) {
        Item item = buscar(id);
        item.setNome(dados.getNome());
        item.setDescricao(dados.getDescricao());
        return repository.save(item);
    }

    public void excluir(Long id) { repository.delete(buscar(id)); }
}
