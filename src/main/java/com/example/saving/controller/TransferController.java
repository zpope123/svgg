package com.example.saving.controller;

import com.example.saving.dto.TransferDTO;
import com.example.saving.dto.TransferResponseDTO;
import com.example.saving.services.SavingServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfer")
@CrossOrigin(origins = "*")
public class TransferController {

    private final SavingServices savingServices;

    public TransferController(SavingServices savingServices) {
        this.savingServices = savingServices;
    }

    @PostMapping
    public ResponseEntity<TransferResponseDTO> transfer(@RequestBody TransferDTO transferDTO) {
        try {
            TransferResponseDTO response = savingServices.transfer(transferDTO);

            if (response.isSuccess()) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            TransferResponseDTO errorResponse = new TransferResponseDTO(
                    false,
                    "Terjadi kesalahan: " + e.getMessage(),
                    null,
                    null
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}