package insper.substitutiva_arqobj.evento;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/itens")
public class EventoController {
    private final EventoService service;
    public EventoController(EventoService service) { this.service = service; }

    @GetMapping
    public List<Evento> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Evento buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<Evento> criar(@Valid @RequestBody Evento dados) {
        Evento criado = service.criar(dados);
        return ResponseEntity.created(URI.create("/itens/" + criado.getId())).body(criado);
    }

    @PutMapping("/{id}")
    public Evento atualizar(@PathVariable Long id, @Valid @RequestBody Evento dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.excluir(id); }
}
