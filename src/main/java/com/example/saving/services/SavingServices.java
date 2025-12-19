package com.example.saving.services;

import com.example.saving.dto.TransferDTO;
import com.example.saving.dto.TransferResponseDTO;
import com.example.saving.entity.Saving;
import com.example.saving.repository.SavingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SavingServices {

    private final SavingRepository savingRepository;

    public SavingServices(SavingRepository savingRepository) {
        this.savingRepository = savingRepository;
    }

    public List<Saving> getAllSaving() {
        return savingRepository.findAll();
    }

    public Optional<Saving> getSavingById(Long id) {
        return savingRepository.findById(id);
    }

    public Optional<Saving> getSavingByName(String name) {
        return savingRepository.findByName(name);
    }

    public Optional<Saving> getSavingByAccountNumber(String accountNumber) {
        return savingRepository.findByAccountNumber(accountNumber);
    }

    public Saving createSaving(Saving saving) {
        return savingRepository.save(saving);
    }

    public Saving updateSaving(Long id, Saving savingDetails) {
        Saving saving = savingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Saving not found with id: " + id));

        saving.setName(savingDetails.getName());
        saving.setAccountNumber(savingDetails.getAccountNumber());
        saving.setBalance(savingDetails.getBalance());

        return savingRepository.save(saving);
    }

    public void deleteSaving(Long id) {
        savingRepository.deleteById(id);
    }

    public List<Saving> getSavingsByCustomerId(Long customerId) {
        return savingRepository.findByCustomerId(customerId);
    }

    @Transactional
    public TransferResponseDTO transfer(TransferDTO transferDTO) {
        // Validasi input
        if (transferDTO.getNominal() == null || transferDTO.getNominal() <= 0) {
            return new TransferResponseDTO(false, "Nominal transfer harus lebih dari 0", null, null);
        }

        if (transferDTO.getNomorRekeningPengirim() == null || transferDTO.getNomorRekeningPengirim().trim().isEmpty()) {
            return new TransferResponseDTO(false, "Nomor rekening pengirim tidak boleh kosong", null, null);
        }

        if (transferDTO.getNomorRekeningPenerima() == null || transferDTO.getNomorRekeningPenerima().trim().isEmpty()) {
            return new TransferResponseDTO(false, "Nomor rekening penerima tidak boleh kosong", null, null);
        }

        if (transferDTO.getNomorRekeningPengirim().equals(transferDTO.getNomorRekeningPenerima())) {
            return new TransferResponseDTO(false, "Nomor rekening pengirim dan penerima tidak boleh sama", null, null);
        }

        // Cari rekening pengirim
        Optional<Saving> pengirimOpt = savingRepository.findByAccountNumber(transferDTO.getNomorRekeningPengirim());
        if (pengirimOpt.isEmpty()) {
            return new TransferResponseDTO(false, "Rekening pengirim tidak ditemukan", null, null);
        }

        // Cari rekening penerima
        Optional<Saving> penerimaOpt = savingRepository.findByAccountNumber(transferDTO.getNomorRekeningPenerima());
        if (penerimaOpt.isEmpty()) {
            return new TransferResponseDTO(false, "Rekening penerima tidak ditemukan", null, null);
        }

        Saving pengirim = pengirimOpt.get();
        Saving penerima = penerimaOpt.get();

        // Cek saldo pengirim
        if (pengirim.getBalance() < transferDTO.getNominal()) {
            return new TransferResponseDTO(false, "Saldo tidak mencukupi", pengirim.getBalance(), penerima.getBalance());
        }

        // Proses transfer
        pengirim.setBalance(pengirim.getBalance() - transferDTO.getNominal());
        penerima.setBalance(penerima.getBalance() + transferDTO.getNominal());

        // Simpan perubahan
        savingRepository.save(pengirim);
        savingRepository.save(penerima);

        return new TransferResponseDTO(
                true,
                "Transfer berhasil",
                pengirim.getBalance(),
                penerima.getBalance()
        );
    }
}