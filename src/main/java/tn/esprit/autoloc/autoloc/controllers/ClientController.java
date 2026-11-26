
package tn.esprit.autoloc.autoloc.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.autoloc.domain.Client;
import tn.esprit.autoloc.autoloc.dto.ClientDTO;
import tn.esprit.autoloc.autoloc.mapper.ClientMapper;
import tn.esprit.autoloc.autoloc.service.ClientService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final ClientService clientService;
    private final ClientMapper clientMapper;

    public ClientController(ClientService clientService,
                            ClientMapper clientMapper) {
        this.clientService = clientService;
        this.clientMapper = clientMapper;
    }

    @GetMapping
    public List<ClientDTO> getAllClients() {
        return clientService.retrieveAllClients()
                .stream()
                .map(clientMapper::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public ClientDTO getClient(@PathVariable Long id) {
        Client client = clientService.retrieveClient(id);
        return clientMapper.toDTO(client);
    }

    @PutMapping
    public ResponseEntity<?> updateClient(
            @Valid @RequestBody ClientDTO clientDTO,
            BindingResult result) {

        if (result.hasErrors()) {
            List<String> erreurs = result.getFieldErrors()
                    .stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.toList());

            return ResponseEntity.badRequest().body(erreurs);
        }

        Client client = clientMapper.toEntity(clientDTO);
        Client updatedClient = clientService.updateClient(client);

        return ResponseEntity.ok(clientMapper.toDTO(updatedClient));
    }

    @DeleteMapping
    public void deleteClient(@RequestParam Long id) {
        clientService.removeClient(id);
    }
    @PostMapping
    public ClientDTO addClient(@Valid @RequestBody ClientDTO clientDTO) {
        Client client = clientMapper.toEntity(clientDTO);
        Client savedClient = clientService.addClient(client);
        return clientMapper.toDTO(savedClient);
    }
}
