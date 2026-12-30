package com.estudo.medicos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.estudo.medicos.dto.MedicoRequestDTO;
import com.estudo.medicos.dto.MedicoResponseDTO;
import com.estudo.medicos.entity.Medico;
import com.estudo.medicos.service.MedicoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/medicos")
public class MedicoController {
    
    // Dependência do serviço de médicos, que será injetada pelo Spring
    private final MedicoService medicoService;

    // Construtor que recebe o serviço de médicos como parâmetro
    public MedicoController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    // Endpoint para cadastrar um novo médico
    @PostMapping
    public ResponseEntity<MedicoResponseDTO> cadastrar(@Valid @RequestBody MedicoRequestDTO dto){
        Medico medico = medicoService.cadastrarMedico(dto.toEntity());
        URI uri = URI.create("/medicos/" + medico.getId());
        return ResponseEntity.created(uri).body(MedicoResponseDTO.fromEntity(medico));
    }

    // Endpoint para listar todos os médicos ativos
    @GetMapping
    public List<MedicoResponseDTO> listar(){
        return medicoService.listarMedicos().stream()
            .map(MedicoResponseDTO::fromEntity)
            .toList();
    }

    // Busca um médico pelo ID: 200 OK
    @GetMapping("/{id}")
    public MedicoResponseDTO buscarPorId(@PathVariable Long id) {
        return MedicoResponseDTO.fromEntity(medicoService.buscarMedicoPorId(id));
    }

    // Atualiza um médico: 200 OK
    @PutMapping("/{id}")
    public MedicoResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody MedicoRequestDTO dto) {
        return MedicoResponseDTO.fromEntity(medicoService.atualizarMedico(id, dto.toEntity()));
    }

    // Desativa um médico: 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        medicoService.excluirMedico(id);
        return ResponseEntity.noContent().build();
    }
}
