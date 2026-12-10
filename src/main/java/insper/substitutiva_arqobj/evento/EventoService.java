package insper.substitutiva_arqobj.evento;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class EventoService {
    private final EventoRepository repository;

    public EventoService(EventoRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Evento> listar() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Evento buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
    }

    public Evento criar(Evento evento) {
        evento.setId(null);
        return repository.save(evento);
    }

    public Evento atualizar(Long id, Evento dados) {
        Evento evento = buscar(id);
        evento.setNome(dados.getNome());
        evento.setDescricao(dados.getDescricao());
        return repository.save(evento);
    }

    public void excluir(Long id) { repository.delete(buscar(id)); }
}
